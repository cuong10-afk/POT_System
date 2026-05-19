/**
 * PackageListPage.jsx — Mua gói học (POST /api/packages/purchase)
 */
import { useState, useEffect } from "react";
import api from "../../api/axiosConfig";
import { unwrap, apiMessage } from "../../api/apiHelpers";
import toast from "react-hot-toast";

const fmt = (n) => (n || 0).toLocaleString("vi-VN");
const selStyle = {
  width: "100%",
  padding: "0.7rem 1rem",
  background: "rgba(255,255,255,0.07)",
  border: "1px solid rgba(255,255,255,0.15)",
  borderRadius: "0.5rem",
  color: "#f1f5f9",
  boxSizing: "border-box",
};

export default function PackageListPage() {
  const [packages, setPackages] = useState([]);
  const [students, setStudents] = useState([]);
  const [grades, setGrades] = useState([]);
  const [wallet, setWallet] = useState(null);
  const [selected, setSelected] = useState(null);
  const [studentId, setStudentId] = useState("");
  const [gradeId, setGradeId] = useState("");
  const [buying, setBuying] = useState(false);

  const loadWallet = () =>
    api
      .get("/wallet/my")
      .then((r) => setWallet(unwrap(r) || r.data))
      .catch(() => {});

  useEffect(() => {
    api.get("/packages/active").then((r) => {
      const d = unwrap(r);
      setPackages(Array.isArray(d) ? d : d?.data || []);
    });
    api.get("/users/my-students").then((r) => setStudents(unwrap(r) || []));
    api.get("/grades/active").then((r) => {
      const d = unwrap(r);
      setGrades(Array.isArray(d) ? d : d?.data || []);
    });
    loadWallet();
  }, []);

  const purchase = async () => {
    if (!studentId) return toast.error("Chọn học sinh");
    if (!gradeId) return toast.error("Chọn lớp học");
    if (!selected) return;
    if ((wallet?.balance || 0) < selected.price)
      return toast.error("Số dư không đủ");
    setBuying(true);
    try {
      const res = await api.post("/packages/purchase", {
        packageId: selected.packageId,
        studentId: parseInt(studentId, 10),
        gradeId: parseInt(gradeId, 10),
      });
      const result = unwrap(res);
      toast.success(
        res.data?.message ||
          `Mua gói "${result?.packageName || selected.packageName}" thành công!`,
      );
      setSelected(null);
      setStudentId("");
      setGradeId("");
      loadWallet();
    } catch (err) {
      toast.error(apiMessage(err));
    } finally {
      setBuying(false);
    }
  };

  const tierColor = (i) => ["#38bdf8", "#a78bfa", "#f59e0b"][i % 3];
  const tierBg = (i) =>
    [`rgba(56,189,248,0.1)`, `rgba(167,139,250,0.1)`, `rgba(245,158,11,0.1)`][
      i % 3
    ];

  return (
    <div style={{ padding: "2rem", maxWidth: 1000, margin: "0 auto" }}>
      <div
        style={{
          display: "flex",
          justifyContent: "space-between",
          alignItems: "center",
          marginBottom: "1.5rem",
        }}
      >
        <h1 style={{ color: "#38bdf8", fontSize: "1.4rem", fontWeight: 700 }}>
          📦 Gói học tập
        </h1>
        {wallet && (
          <div
            style={{
              display: "flex",
              alignItems: "center",
              gap: "0.5rem",
              padding: "0.4rem 1rem",
              background: "rgba(34,197,94,0.1)",
              border: "1px solid rgba(34,197,94,0.25)",
              borderRadius: "0.5rem",
            }}
          >
            <span style={{ color: "#64748b", fontSize: "0.8rem" }}>
              Số dư ví:
            </span>
            <span style={{ color: "#22c55e", fontWeight: 700 }}>
              {fmt(wallet.balance)}đ
            </span>
          </div>
        )}
      </div>

      <div
        style={{
          display: "grid",
          gridTemplateColumns: "repeat(auto-fill,minmax(280px,1fr))",
          gap: "1.2rem",
        }}
      >
        {packages.map((pkg, i) => (
          <div
            key={pkg.packageId}
            style={{
              background: tierBg(i),
              border: `1px solid ${tierColor(i)}40`,
              borderRadius: "1.2rem",
              padding: "1.8rem",
              cursor: "pointer",
            }}
            onClick={() => {
              setSelected(pkg);
              setStudentId("");
              setGradeId("");
            }}
          >
            <div style={{ fontSize: "2rem" }}>📚</div>
            <h3
              style={{
                color: tierColor(i),
                fontSize: "1.1rem",
                fontWeight: 700,
              }}
            >
              {pkg.packageName}
            </h3>
            <p style={{ color: "#94a3b8", fontSize: "0.82rem" }}>
              {pkg.description || "Gói học tập"}
            </p>
            <div
              style={{
                marginTop: "1rem",
                display: "flex",
                justifyContent: "space-between",
                alignItems: "center",
              }}
            >
              <div>
                <p
                  style={{
                    color: "#22c55e",
                    fontWeight: 800,
                    fontSize: "1.3rem",
                    margin: 0,
                  }}
                >
                  {fmt(pkg.price)}đ
                </p>
                <p style={{ color: "#64748b", fontSize: "0.75rem" }}>
                  {pkg.duration} tháng
                </p>
              </div>
              <button
                type="button"
                onClick={(e) => {
                  e.stopPropagation();
                  setSelected(pkg);
                }}
                style={{
                  padding: "0.5rem 1rem",
                  background: tierColor(i),
                  border: "none",
                  borderRadius: "0.5rem",
                  fontWeight: 700,
                  cursor: "pointer",
                }}
              >
                Đăng ký
              </button>
            </div>
          </div>
        ))}
      </div>

      {packages.length === 0 && (
        <p style={{ color: "#64748b", textAlign: "center", padding: "3rem" }}>
          Chưa có gói học.
        </p>
      )}

      {selected && (
        <div
          style={{
            position: "fixed",
            inset: 0,
            background: "rgba(0,0,0,0.75)",
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
            zIndex: 999,
          }}
        >
          <div
            style={{
              background: "#1e293b",
              borderRadius: "1.2rem",
              padding: "2rem",
              width: "90%",
              maxWidth: 460,
            }}
          >
            <h3 style={{ color: "#38bdf8" }}>🛒 Xác nhận mua gói</h3>
            <p style={{ color: "#94a3b8", fontSize: "0.875rem" }}>
              {selected.packageName} — {fmt(selected.price)}đ
            </p>
            {students.length === 0 ? (
              <p style={{ color: "#ef4444" }}>
                Chưa liên kết học sinh. <a href="/link-student">Liên kết →</a>
              </p>
            ) : (
              <>
                <label style={{ color: "#64748b", fontSize: "0.82rem" }}>
                  Học sinh
                </label>
                <select
                  value={studentId}
                  onChange={(e) => setStudentId(e.target.value)}
                  style={selStyle}
                >
                  <option value="">-- Chọn --</option>
                  {students.map((s) => (
                    <option key={s.userId} value={s.userId}>
                      {s.fullName}
                    </option>
                  ))}
                </select>
                <label
                  style={{
                    color: "#64748b",
                    fontSize: "0.82rem",
                    display: "block",
                    marginTop: "0.8rem",
                  }}
                >
                  Lớp
                </label>
                <select
                  value={gradeId}
                  onChange={(e) => setGradeId(e.target.value)}
                  style={{ ...selStyle, marginTop: "0.4rem" }}
                >
                  <option value="">-- Chọn lớp --</option>
                  {grades.map((g) => (
                    <option key={g.gradeId} value={g.gradeId}>
                      {g.gradeName}
                    </option>
                  ))}
                </select>
              </>
            )}
            <div
              style={{ display: "flex", gap: "0.8rem", marginTop: "1.2rem" }}
            >
              <button
                type="button"
                onClick={() => setSelected(null)}
                style={{ flex: 1, padding: "0.7rem", cursor: "pointer" }}
              >
                Hủy
              </button>
              <button
                type="button"
                onClick={purchase}
                disabled={buying || !studentId || !gradeId}
                style={{
                  flex: 2,
                  padding: "0.7rem",
                  background: "#0ea5e9",
                  border: "none",
                  borderRadius: "0.5rem",
                  color: "#fff",
                  fontWeight: 700,
                  cursor: "pointer",
                }}
              >
                {buying ? "..." : "Xác nhận mua"}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
