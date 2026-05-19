/**
 * Quản lý câu hỏi trong đề thi — manageTestQuestionServlet
 */
import { useState, useEffect } from "react";
import { useParams, useNavigate } from "react-router-dom";
import api from "../../api/axiosConfig";
import { unwrap } from "../../api/apiHelpers";
import toast from "react-hot-toast";

export default function ManageTestQuestionsPage({ backPath = "/admin/tests" }) {
  const { id } = useParams();
  const navigate = useNavigate();
  const [test, setTest] = useState(null);
  const [linked, setLinked] = useState([]);
  const [search, setSearch] = useState("");
  const [candidates, setCandidates] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = async () => {
    setLoading(true);
    try {
      const [tRes, qRes] = await Promise.all([
        api.get(`/tests/${id}`),
        api.get(`/tests/${id}/questions`),
      ]);
      setTest(tRes.data?.data ?? tRes.data);
      const qData = unwrap(qRes);
      setLinked(Array.isArray(qData) ? qData : (qData?.data ?? []));
    } catch {
      toast.error("Không tải được đề thi");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, [id]);

  const searchQuestions = async (e) => {
    e.preventDefault();
    try {
      const res = await api.get(
        `/questions?search=${encodeURIComponent(search)}&pageSize=20`,
      );
      const raw = res.data?.data ?? res.data;
      setCandidates(raw?.data ?? raw ?? []);
    } catch {
      toast.error("Lỗi tìm câu hỏi");
    }
  };

  const addQuestion = async (questionId) => {
    try {
      await api.post(`/tests/${id}/questions`, { questionId });
      toast.success("Đã thêm câu hỏi");
      load();
    } catch (err) {
      toast.error(err.response?.data?.message || "Không thể thêm");
    }
  };

  const removeQuestion = async (tqId) => {
    if (!confirm("Xóa câu hỏi khỏi đề?")) return;
    try {
      await api.delete(`/tests/${id}/questions/${tqId}`);
      toast.success("Đã xóa");
      load();
    } catch {
      toast.error("Thất bại");
    }
  };

  if (loading)
    return <p style={{ padding: "2rem", color: "#94a3b8" }}>Đang tải...</p>;

  return (
    <div style={{ padding: "2rem", maxWidth: 900, margin: "0 auto" }}>
      <button
        type="button"
        onClick={() => navigate(backPath)}
        style={{
          background: "none",
          border: "none",
          color: "#38bdf8",
          cursor: "pointer",
          marginBottom: "1rem",
        }}
      >
        ← Quay lại
      </button>
      <h1 style={{ color: "#38bdf8", marginBottom: "0.5rem" }}>
        Câu hỏi trong đề
      </h1>
      <p style={{ color: "#94a3b8", marginBottom: "1.5rem" }}>
        {test?.testName || `Đề #${id}`}
      </p>

      <h3 style={{ color: "#e2e8f0", fontSize: "1rem" }}>
        Đã gắn ({linked.length})
      </h3>
      <ul style={{ listStyle: "none", padding: 0, margin: "0 0 1.5rem" }}>
        {linked.map((q, i) => (
          <li
            key={q.testQuestionId || q.questionId}
            style={{
              display: "flex",
              justifyContent: "space-between",
              alignItems: "center",
              padding: "0.75rem",
              background: "rgba(255,255,255,0.04)",
              borderRadius: "0.5rem",
              marginBottom: "0.5rem",
            }}
          >
            <span style={{ color: "#cbd5e1" }}>
              {i + 1}. {q.questionContent || `Câu #${q.questionId}`}
            </span>
            <button
              type="button"
              onClick={() => removeQuestion(q.testQuestionId)}
              style={{
                color: "#ef4444",
                background: "none",
                border: "none",
                cursor: "pointer",
              }}
            >
              Xóa
            </button>
          </li>
        ))}
        {linked.length === 0 && (
          <p style={{ color: "#64748b" }}>Chưa có câu hỏi</p>
        )}
      </ul>

      <form
        onSubmit={searchQuestions}
        style={{ display: "flex", gap: "0.5rem", marginBottom: "1rem" }}
      >
        <input
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          placeholder="Tìm câu hỏi để thêm..."
          style={{
            flex: 1,
            padding: "0.6rem",
            borderRadius: "0.5rem",
            border: "1px solid rgba(255,255,255,0.15)",
            background: "rgba(255,255,255,0.06)",
            color: "#f1f5f9",
          }}
        />
        <button
          type="submit"
          style={{
            padding: "0.6rem 1rem",
            background: "#0ea5e9",
            border: "none",
            borderRadius: "0.5rem",
            color: "#fff",
            cursor: "pointer",
          }}
        >
          Tìm
        </button>
      </form>
      {candidates.map((q) => (
        <div
          key={q.questionId}
          style={{
            display: "flex",
            justifyContent: "space-between",
            padding: "0.6rem",
            borderBottom: "1px solid rgba(255,255,255,0.06)",
          }}
        >
          <span style={{ color: "#94a3b8", fontSize: "0.9rem" }}>
            {q.questionContent}
          </span>
          <button
            type="button"
            onClick={() => addQuestion(q.questionId)}
            style={{
              color: "#22c55e",
              background: "none",
              border: "none",
              cursor: "pointer",
            }}
          >
            + Thêm
          </button>
        </div>
      ))}
    </div>
  );
}
