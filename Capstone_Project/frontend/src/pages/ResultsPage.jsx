import React, { useEffect, useState } from "react";
import { apiRequest } from "../api.js";

export default function ResultsPage({ user }) {
  const [results, setResults] = useState([]);
  const [error, setError] = useState("");
  const isStaff = user.role === "FACULTY" || user.role === "ADMIN";

  async function loadResults() {
    try {
      const path = isStaff ? "/api/results" : "/api/results/my-results";
      const data = await apiRequest(path);
      setResults(data);
    } catch (err) {
      setError(err.message);
    }
  }

  useEffect(() => {
    loadResults();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  return (
    <div>
      <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
        <div>
          <h4 className="fw-bold mb-1">{isStaff ? "All Student Results" : "My Examination Results"}</h4>
          <p className="text-muted small mb-0">Evaluated scores, percentages, grades, and publishing status.</p>
        </div>
        <button className="btn btn-light border btn-sm px-3" onClick={loadResults}>
          Refresh Results
        </button>
      </div>
      {error && <div className="alert alert-danger py-2 small rounded-3">{error}</div>}

      <div className="ep-card overflow-hidden">
        <div className="table-responsive">
          <table className="table ep-table">
            <thead>
              <tr>
                <th>Exam</th>
                {isStaff && <th>Student</th>}
                <th>MCQ</th>
                <th>Programming</th>
                <th>Total</th>
                <th>Percentage</th>
                <th>Grade</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {results.map((r) => (
                <tr key={r.id}>
                  <td className="fw-semibold">{r.examTitle}</td>
                  {isStaff && (
                    <td>
                      <div className="fw-medium small">{r.studentName}</div>
                      <div className="text-muted" style={{ fontSize: "0.75rem" }}>{r.studentEmail}</div>
                    </td>
                  )}
                  <td>{r.mcqScore}</td>
                  <td>{r.programmingScore}</td>
                  <td className="fw-bold">{r.totalScore} / {r.maxMarks}</td>
                  <td style={{ minWidth: 140 }}>
                    <div className="d-flex align-items-center gap-2">
                      <div className="progress flex-grow-1" style={{ height: 6 }}>
                        <div
                          className="progress-bar"
                          style={{
                            width: `${r.percentage}%`,
                            background: r.percentage >= 60 ? "#059669" : r.percentage >= 40 ? "#d97706" : "#dc2626"
                          }}
                        />
                      </div>
                      <span className="small fw-semibold">{r.percentage}%</span>
                    </div>
                  </td>
                  <td><span className="ep-badge ep-badge-indigo">{r.grade}</span></td>
                  <td>
                    <span className={`ep-badge ${r.status === "PUBLISHED" ? "ep-badge-green" : "ep-badge-amber"}`}>
                      {r.status}
                    </span>
                  </td>
                </tr>
              ))}
              {results.length === 0 && (
                <tr>
                  <td colSpan={isStaff ? 8 : 7} className="text-center text-muted py-5">
                    No results available yet.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
