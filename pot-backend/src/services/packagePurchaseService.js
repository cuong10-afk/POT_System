/**
 * Mua gói học — logic giống PurchasePackageServlet.java
 */
const { sql, getPool } = require('../config/db');
const packageDao = require('../dao/packageDao');
const walletDao = require('../dao/walletDao');
const studentPackageDao = require('../dao/studentPackageDao');
const subjectDao = require('../dao/subjectDao');
const userDao = require('../dao/userDao');

class PurchaseError extends Error {
  constructor(message, status = 400) {
    super(message);
    this.status = status;
  }
}

const purchasePackage = async ({ parentId, studentId, packageId, gradeId }) => {
  const parent = await userDao.getUserById(parentId);
  if (!parent || parent.role !== 'Parent') {
    throw new PurchaseError('Chỉ phụ huynh mới được mua gói', 403);
  }

  const student = await userDao.getUserById(studentId);
  if (!student || student.role !== 'Student') {
    throw new PurchaseError('Không tìm thấy học sinh', 404);
  }
  if (student.parentId !== parentId) {
    throw new PurchaseError('Học sinh không thuộc tài khoản phụ huynh này', 403);
  }

  const pkg = await packageDao.getById(packageId);
  if (!pkg || pkg.status !== 'active') {
    throw new PurchaseError('Gói học không hợp lệ hoặc đã ngừng bán', 404);
  }

  if (await studentPackageDao.hasActivePackageForGrade(studentId, packageId, gradeId)) {
    throw new PurchaseError('Học sinh đã có gói này cho lớp đã chọn', 409);
  }

  const subjectIds = await subjectDao.getSubjectIdsByGradeId(gradeId);
  if (!subjectIds.length) {
    throw new PurchaseError('Không có môn học nào cho lớp này', 400);
  }

  await walletDao.createIfNotExists(parentId, 0);
  const wallet = await walletDao.getByParentId(parentId);
  if (!wallet || wallet.balance < pkg.price) {
    throw new PurchaseError('Số dư ví không đủ để mua gói này', 400);
  }

  const startDate = new Date();
  const endDate = new Date(startDate);
  endDate.setMonth(endDate.getMonth() + Number(pkg.duration));

  const pool = await getPool();
  const tx = new sql.Transaction(pool);
  await tx.begin();

  try {
    const newBalance = wallet.balance - pkg.price;
    await tx.request()
      .input('balance', sql.Float, newBalance)
      .input('walletId', sql.Int, wallet.walletId)
      .query('UPDATE [Wallet] SET balance = @balance, last_updated = GETDATE() WHERE wallet_id = @walletId');

    let firstStudentPackageId = 0;
    for (const subjectId of subjectIds) {
      const ins = await tx.request()
        .input('studentId', sql.Int, studentId)
        .input('packageId', sql.Int, packageId)
        .input('subjectId', sql.Int, subjectId)
        .input('gradeId', sql.Int, gradeId)
        .input('startDate', sql.Date, startDate)
        .input('endDate', sql.Date, endDate)
        .query(`INSERT INTO StudentPackage (student_id, package_id, subject_id, grade_id, start_date, end_date, status)
                OUTPUT INSERTED.student_package_id
                VALUES (@studentId, @packageId, @subjectId, @gradeId, @startDate, @endDate, 'Active')`);
      if (!firstStudentPackageId && ins.recordset.length) {
        firstStudentPackageId = ins.recordset[0].student_package_id;
      }
    }

    const wtResult = await tx.request()
      .input('walletId', sql.Int, wallet.walletId)
      .input('amount', sql.Float, pkg.price)
      .input('transactionType', sql.NVarChar, 'Purchase')
      .input('status', sql.NVarChar, 'Completed')
      .query(`INSERT INTO [WalletTransaction] (wallet_id, amount, transaction_type, transaction_date, status)
              OUTPUT INSERTED.transaction_id
              VALUES (@walletId, @amount, @transactionType, GETDATE(), @status)`);

    await tx.request()
      .input('userId', sql.Int, parentId)
      .input('packageId', sql.Int, packageId)
      .input('studentPackageId', sql.Int, firstStudentPackageId || null)
      .input('menteeCount', sql.Int, 1)
      .input('amount', sql.Float, pkg.price)
      .input('status', sql.NVarChar, 'Completed')
      .query(`INSERT INTO [Transaction] (user_id, package_id, student_package_id, mentee_count, amount, transaction_date, status)
              VALUES (@userId, @packageId, @studentPackageId, @menteeCount, @amount, GETDATE(), @status)`);

    await tx.commit();

    return {
      studentPackageId: firstStudentPackageId,
      walletTransactionId: wtResult.recordset[0]?.transaction_id,
      newBalance,
      packageName: pkg.packageName,
      endDate,
    };
  } catch (err) {
    await tx.rollback();
    throw err;
  }
};

module.exports = { purchasePackage, PurchaseError };
