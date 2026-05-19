/**
 * App.jsx — Router chính, thay thế web.xml URL mapping
 */
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { Toaster } from 'react-hot-toast';
import { AuthProvider } from './context/AuthContext';
import ProtectedRoute from './components/ProtectedRoute';
import AppLayout from './components/AppLayout';
import { useAuth } from './context/AuthContext';

// Auth pages
import LoginPage    from './pages/auth/LoginPage';
import RegisterPage from './pages/auth/RegisterPage';
import ForgotPasswordPage from './pages/auth/ForgotPasswordPage';
import ResetPasswordPage from './pages/auth/ResetPasswordPage';

// Admin pages
import AdminDashboardPage  from './pages/admin/AdminDashboardPage';
import AdminGradeList      from './pages/admin/GradeListPage';
import AdminSubjectList    from './pages/admin/SubjectListPage';
import AdminChapterList    from './pages/admin/ChapterListPage';
import AdminLessonList     from './pages/admin/LessonListPage';
import AdminUserList       from './pages/admin/UserListPage';
import AdminQuestionList   from './pages/admin/QuestionListPage';
import AdminTestList       from './pages/admin/TestListPage';
import AdminTransactionList from './pages/admin/TransactionListPage';
import ReportListPage      from './pages/admin/ReportListPage';

import CmDashboardPage from './pages/cm/CmDashboardPage';
import ApproverDashboardPage from './pages/approver/ApproverDashboardPage';
import ApproverTestListPage from './pages/approver/ApproverTestListPage';
import ApproverLessonListPage from './pages/approver/ApproverLessonListPage';
import ApproverLessonReviewPage from './pages/approver/ApproverLessonReviewPage';

// Student pages
import DashboardPage       from './pages/student/DashboardPage';
import LessonListPage      from './pages/student/LessonListPage';
import LessonDetailPage    from './pages/student/LessonDetailPage';
import TakeTestPage        from './pages/student/TakeTestPage';
import TestResultPage      from './pages/student/TestResultPage';
import PracticeHistoryPage from './pages/student/PracticeHistoryPage';
import LearningStatsPage   from './pages/student/LearningStatsPage';

// Parent pages
import PackageListPage  from './pages/parent/PackageListPage';
import WalletPage       from './pages/parent/WalletPage';
import LinkStudentPage  from './pages/parent/LinkStudentPage';
import PaymentResultPage from './pages/parent/PaymentResultPage';

// Shared pages
import ProfilePage      from './pages/shared/ProfilePage';
import EditProfilePage  from './pages/shared/EditProfilePage';
import NotificationPage from './pages/shared/NotificationPage';
import AIChatPage       from './pages/shared/AIChatPage';
import NotFoundPage     from './pages/shared/NotFoundPage';
import LandingPage      from './pages/public/LandingPage';
import AdminPackageListPage from './pages/admin/PackageListPage';
import IncomeManagementPage from './pages/admin/IncomeManagementPage';
import StudentTestListPage from './pages/student/TestListPage';
import MentorDashboardPage from './pages/mentor/MentorDashboardPage';
import MentorAssignmentDetailPage from './pages/mentor/MentorAssignmentDetailPage';
import ManageTestQuestionsPage from './pages/shared/ManageTestQuestionsPage';
import MentorAssignmentsPage from './pages/admin/MentorAssignmentsPage';
import WalletTopUpPage from './pages/admin/WalletTopUpPage';
import WalletTransactionsPage from './pages/admin/WalletTransactionsPage';
import ApproverTestDetailPage from './pages/approver/ApproverTestDetailPage';
import GradeBrowsePage from './pages/student/GradeBrowsePage';
import CmAiToolsPage from './pages/cm/CmAiToolsPage';
import CmLessonDetailPage from './pages/cm/CmLessonDetailPage';
import AdminCvListPage from './pages/admin/AdminCvListPage';

// Smart dashboard redirect based on role
function SmartDashboard() {
  const { isAdmin, isContentManager, isContentApprover, isParent, isMentor } = useAuth();
  if (isAdmin) return <AdminDashboardPage />;
  if (isContentManager) return <CmDashboardPage />;
  if (isContentApprover) return <ApproverDashboardPage />;
  if (isParent) return <Navigate to="/packages" replace />;
  if (isMentor) return <Navigate to="/mentor" replace />;
  return <DashboardPage />;
}

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Toaster
          position="top-right"
          toastOptions={{
            duration: 3000,
            style: { background: '#1e293b', color: '#f1f5f9', border: '1px solid rgba(255,255,255,0.1)' },
          }}
        />
        <AppLayout>
          <Routes>
            {/* ── Public ── */}
            <Route path="/login"    element={<LoginPage />} />
            <Route path="/register" element={<RegisterPage />} />
            <Route path="/forgot-password" element={<ForgotPasswordPage />} />
            <Route path="/reset-password" element={<ResetPasswordPage />} />
            <Route path="/"         element={<LandingPage />} />

            {/* ── Any logged-in user ── */}
            <Route path="/dashboard"     element={<ProtectedRoute><SmartDashboard /></ProtectedRoute>} />
            <Route path="/profile"       element={<ProtectedRoute><ProfilePage /></ProtectedRoute>} />
            <Route path="/profile/edit"  element={<ProtectedRoute><EditProfilePage /></ProtectedRoute>} />
            <Route path="/notifications" element={<ProtectedRoute><NotificationPage /></ProtectedRoute>} />
            <Route path="/ai-chat"       element={<ProtectedRoute><AIChatPage /></ProtectedRoute>} />

            {/* ── Student ── */}
            <Route path="/lessons"                     element={<ProtectedRoute roles={['Student']}><LessonListPage /></ProtectedRoute>} />
            <Route path="/lessons/:id"                 element={<ProtectedRoute roles={['Student']}><LessonDetailPage /></ProtectedRoute>} />
            <Route path="/tests/:id/take"              element={<ProtectedRoute roles={['Student']}><TakeTestPage /></ProtectedRoute>} />
            <Route path="/tests/result/:attemptId"     element={<ProtectedRoute roles={['Student']}><TestResultPage /></ProtectedRoute>} />
            <Route path="/practice-history"            element={<ProtectedRoute roles={['Student']}><PracticeHistoryPage /></ProtectedRoute>} />
            <Route path="/learning-stats"              element={<ProtectedRoute roles={['Student']}><LearningStatsPage /></ProtectedRoute>} />
            <Route path="/tests"                       element={<ProtectedRoute roles={['Student']}><StudentTestListPage /></ProtectedRoute>} />
            <Route path="/grades"                       element={<ProtectedRoute roles={['Student']}><GradeBrowsePage /></ProtectedRoute>} />

            {/* ── Mentor ── */}
            <Route path="/mentor" element={<ProtectedRoute roles={['Mentor']}><MentorDashboardPage /></ProtectedRoute>} />
            <Route path="/mentor/assignments/:assignmentId" element={<ProtectedRoute roles={['Mentor']}><MentorAssignmentDetailPage /></ProtectedRoute>} />

            {/* ── Parent ── */}
            <Route path="/packages"      element={<ProtectedRoute roles={['Parent']}><PackageListPage /></ProtectedRoute>} />
            <Route path="/wallet"        element={<ProtectedRoute roles={['Parent']}><WalletPage /></ProtectedRoute>} />
            <Route path="/wallet/payment-result" element={<ProtectedRoute roles={['Parent']}><PaymentResultPage /></ProtectedRoute>} />
            <Route path="/link-student"  element={<ProtectedRoute roles={['Parent']}><LinkStudentPage /></ProtectedRoute>} />

            {/* ── Admin ── */}
            <Route path="/admin/grades"       element={<ProtectedRoute roles={['Admin']}><AdminGradeList /></ProtectedRoute>} />
            <Route path="/admin/subjects"     element={<ProtectedRoute roles={['Admin']}><AdminSubjectList /></ProtectedRoute>} />
            <Route path="/admin/chapters"     element={<ProtectedRoute roles={['Admin']}><AdminChapterList /></ProtectedRoute>} />
            <Route path="/admin/lessons-mgmt" element={<ProtectedRoute roles={['Admin']}><AdminLessonList /></ProtectedRoute>} />
            <Route path="/admin/users"        element={<ProtectedRoute roles={['Admin']}><AdminUserList /></ProtectedRoute>} />
            <Route path="/admin/questions"    element={<ProtectedRoute roles={['Admin']}><AdminQuestionList /></ProtectedRoute>} />
            <Route path="/admin/tests"        element={<ProtectedRoute roles={['Admin']}><AdminTestList /></ProtectedRoute>} />
            <Route path="/admin/transactions" element={<ProtectedRoute roles={['Admin']}><AdminTransactionList /></ProtectedRoute>} />
            <Route path="/admin/packages"     element={<ProtectedRoute roles={['Admin']}><AdminPackageListPage /></ProtectedRoute>} />
            <Route path="/admin/income"       element={<ProtectedRoute roles={['Admin']}><IncomeManagementPage /></ProtectedRoute>} />
            <Route path="/admin/reports"      element={<ProtectedRoute roles={['Admin']}><ReportListPage /></ProtectedRoute>} />
            <Route path="/admin/tests/:id/questions" element={<ProtectedRoute roles={['Admin']}><ManageTestQuestionsPage backPath="/admin/tests" /></ProtectedRoute>} />
            <Route path="/admin/mentor-assignments" element={<ProtectedRoute roles={['Admin']}><MentorAssignmentsPage /></ProtectedRoute>} />
            <Route path="/admin/wallet-topup" element={<ProtectedRoute roles={['Admin']}><WalletTopUpPage /></ProtectedRoute>} />
            <Route path="/admin/wallet-transactions" element={<ProtectedRoute roles={['Admin']}><WalletTransactionsPage /></ProtectedRoute>} />
            <Route path="/admin/cv" element={<ProtectedRoute roles={['Admin']}><AdminCvListPage /></ProtectedRoute>} />

            {/* ── Content Manager ── */}
            <Route path="/cm"              element={<ProtectedRoute roles={['Content Manager']}><CmDashboardPage /></ProtectedRoute>} />
            <Route path="/cm/subjects"    element={<ProtectedRoute roles={['Content Manager']}><AdminSubjectList /></ProtectedRoute>} />
            <Route path="/cm/chapters"    element={<ProtectedRoute roles={['Content Manager']}><AdminChapterList /></ProtectedRoute>} />
            <Route path="/cm/lessons"     element={<ProtectedRoute roles={['Content Manager']}><AdminLessonList /></ProtectedRoute>} />
            <Route path="/cm/questions"   element={<ProtectedRoute roles={['Content Manager']}><AdminQuestionList /></ProtectedRoute>} />
            <Route path="/cm/tests"        element={<ProtectedRoute roles={['Content Manager']}><AdminTestList /></ProtectedRoute>} />
            <Route path="/cm/reports"      element={<ProtectedRoute roles={['Content Manager']}><ReportListPage /></ProtectedRoute>} />
            <Route path="/cm/tests/:id/questions" element={<ProtectedRoute roles={['Content Manager']}><ManageTestQuestionsPage backPath="/cm/tests" /></ProtectedRoute>} />
            <Route path="/cm/lessons/:id" element={<ProtectedRoute roles={['Content Manager']}><CmLessonDetailPage /></ProtectedRoute>} />
            <Route path="/cm/ai-tools" element={<ProtectedRoute roles={['Content Manager']}><CmAiToolsPage /></ProtectedRoute>} />

            {/* ── Content Approver ── */}
            <Route path="/approver"                  element={<ProtectedRoute roles={['Content Approver']}><ApproverDashboardPage /></ProtectedRoute>} />
            <Route path="/approver/grades"          element={<ProtectedRoute roles={['Content Approver']}><AdminGradeList /></ProtectedRoute>} />
            <Route path="/approver/subjects"         element={<ProtectedRoute roles={['Content Approver']}><AdminSubjectList /></ProtectedRoute>} />
            <Route path="/approver/lessons"         element={<ProtectedRoute roles={['Content Approver']}><ApproverLessonListPage /></ProtectedRoute>} />
            <Route path="/approver/lessons/:id"     element={<ProtectedRoute roles={['Content Approver']}><ApproverLessonReviewPage /></ProtectedRoute>} />
            <Route path="/approver/tests"           element={<ProtectedRoute roles={['Content Approver']}><ApproverTestListPage /></ProtectedRoute>} />
            <Route path="/approver/tests/:id"      element={<ProtectedRoute roles={['Content Approver']}><ApproverTestDetailPage /></ProtectedRoute>} />
            <Route path="/approver/reports"         element={<ProtectedRoute roles={['Content Approver']}><ReportListPage /></ProtectedRoute>} />

            {/* ── 404 ── */}
            <Route path="*" element={<NotFoundPage />} />
          </Routes>
        </AppLayout>
      </AuthProvider>
    </BrowserRouter>
  );
}
