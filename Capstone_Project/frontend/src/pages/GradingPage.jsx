import React, { useEffect, useState } from "react";
import { apiRequest } from "../api.js";

// Faculty marks programming answers manually (student code is never executed)
export default function GradingPage() {
  const [submissions, setSubmissions] = useState([]);
  const [marksMap, setMarksMap] = useState({});
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  async function loadPending() {
    try {
      const data = await apiRequest("/api/assessments/pending-programming");
      setSubmissions(data);
    } catch (err) {
      setError(err.message);
    }
  }

  useEffect(() => {
    loadPending();
  }, []);

  async function submitGrades(attemptId, progAnswers) {
    setMessage("");
    setError("");
    try {
      const grades = progAnswers.map((ans) => ({
        questionId: ans.questionId,
        marksAwarded: Number(marksMap[`${attemptId}-${ans.questionId}`] || 0)
      }));
      await apiRequest(`/api/assessments/${attemptId}/grade-programming`, {
        method: "POST",
        body: JSON.stringify(grades)
      });
      setMessage("Manual marks saved and final result updated!");
      loadPending();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div>
      <div className="mb-4">
        <h4 className="fw-bold mb-1">Manual Programming Evaluation</h4>
        <p className="text-muted small mb-0">
          Review submitted code responses safely and assign manual marks. Student code is never executed.
        </p>
      </div>
      {message && <div className="alert alert-success py-2 small rounded-3">{message}</div>}
      {error && <div className="alert alert-danger py-2 small rounded-3">{error}</div>}

      {submissions.length === 0 ? (
        <div className="ep-card">
          <div className="ep-card-body text-center py-5">
            <h6 className="fw-bold mb-1">All caught up!</h6>
            <p className="text-muted small mb-0">There are no pending programming submissions awaiting review.</p>
          </div>
        </div>
      ) : (
        submissions.map(({ attempt, programmingAnswers }) => (
          <div className="ep-card mb-3" key={attempt.id}>
            <div className="ep-card-header flex-wrap">
              <div className="d-flex align-items-center gap-2">
                <div className="ep-avatar" style={{ width: 32, height: 32, fontSize: "0.75rem" }}>
                  {(attempt.studentName || "S").slice(0, 2).toUpperCase()}
                </div>
                <div>
                  <div className="fw-bold small">{attempt.examTitle}</div>
                  <div className="text-muted" style={{ fontSize: "0.75rem" }}>
                    {attempt.studentName} ({attempt.studentEmail})
                  </div>
                </div>
              </div>
              <span className="ep-badge ep-badge-indigo">MCQ Score: {attempt.mcqScore}</span>
            </div>
            <div className="ep-card-body">
              {programmingAnswers.map((ans) => (
                <div className="mb-3" key={ans.id}>
                  <div className="d-flex justify-content-between align-items-center mb-2">
                    <span className="fw-semibold small">Question #{ans.questionId}</span>
                    <span className="ep-badge ep-badge-slate">Max: {ans.maxMarks} marks</span>
                  </div>
                  <pre
                    className="font-mono-code p-3 rounded-3 small mb-2"
                    style={{ background: "#0f172a", color: "#e2e8f0", overflowX: "auto" }}
                  >
                    {ans.codeAnswer || "// No answer submitted"}
                  </pre>
                  <div className="d-flex align-items-center gap-2">
                    <label className="form-label small mb-0">Marks Awarded:</label>
                    <input
                      type="number"
                      min="0"
                      max={ans.maxMarks}
                      className="form-control form-control-sm"
                      style={{ width: 100 }}
                      value={marksMap[`${attempt.id}-${ans.questionId}`] ?? 0}
                      onChange={(e) =>
                        setMarksMap((prev) => ({
                          ...prev,
                          [`${attempt.id}-${ans.questionId}`]: e.target.value
                        }))
                      }
                    />
                  </div>
                </div>
              ))}
              <button
                className="btn btn-success btn-sm px-3"
                onClick={() => submitGrades(attempt.id, programmingAnswers)}
              >
                Save Marks &amp; Publish Final Result
              </button>
            </div>
          </div>
        ))
      )}
    </div>
  );
}
