import React, { useEffect, useState } from "react";
import { apiRequest } from "../api.js";
import TakeExamPage from "./TakeExamPage.jsx";
import { IconClock, IconCheck } from "../components/Icons.jsx";

export default function StudentExamsPage({ onExamSubmitted }) {
  const [exams, setExams] = useState([]);
  const [attempts, setAttempts] = useState([]);
  const [activeExam, setActiveExam] = useState(null);
  const [activeAttempt, setActiveAttempt] = useState(null);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  async function loadData() {
    try {
      const [examData, attemptData] = await Promise.all([
        apiRequest("/api/exams"),
        apiRequest("/api/assessments/my-attempts")
      ]);
      setExams(examData);
      setAttempts(attemptData);
    } catch (err) {
      setError(err.message);
    }
  }

  useEffect(() => {
    loadData();
  }, []);

  async function startExam(exam) {
    setError("");
    setMessage("");
    try {
      const attempt = await apiRequest(`/api/assessments/start/${exam.id}`, {
        method: "POST"
      });
      setActiveExam(exam);
      setActiveAttempt(attempt);
    } catch (err) {
      setError(err.message);
    }
  }

  if (activeExam && activeAttempt) {
    return (
      <TakeExamPage
        exam={activeExam}
        attempt={activeAttempt}
        onFinish={(result, isAuto) => {
          setActiveExam(null);
          setActiveAttempt(null);
          setMessage(
            `${isAuto ? "Time is up! Your exam was automatically submitted." : "Exam submitted successfully!"} ` +
            `MCQ Score: ${result.mcqScore}/${result.maxMarks} (Status: ${result.status}).`
          );
          loadData();
          if (onExamSubmitted) onExamSubmitted();
        }}
      />
    );
  }

  const attemptedExamIds = new Set(attempts.map((a) => a.examId));

  return (
    <div>
      <div className="mb-4">
        <h4 className="fw-bold mb-1">Available Examinations</h4>
        <p className="text-muted small mb-0">Each student is allowed one attempt per examination.</p>
      </div>
      {message && <div className="alert alert-success py-2 small rounded-3">{message}</div>}
      {error && <div className="alert alert-danger py-2 small rounded-3">{error}</div>}

      <div className="row g-3">
        {exams.map((exam) => {
          const alreadyDone = attemptedExamIds.has(exam.id);
          return (
            <div className="col-md-6" key={exam.id}>
              <div className="ep-card ep-card-hover h-100 overflow-hidden">
                <div style={{ height: 4, background: alreadyDone ? "#059669" : "#4f46e5" }} />
                <div className="ep-card-body d-flex flex-column h-100">
                  <div className="d-flex justify-content-between align-items-start gap-2 mb-2">
                    <span className="ep-badge ep-badge-slate">{exam.subject || "General"}</span>
                    {alreadyDone ? (
                      <span className="ep-badge ep-badge-green"><IconCheck size={13} /> Attempted</span>
                    ) : (
                      <span className="ep-badge ep-badge-indigo"><IconClock size={13} /> {exam.durationMinutes} min</span>
                    )}
                  </div>
                  <h5 className="fw-bold mb-1">{exam.title}</h5>
                  <p className="text-muted small mb-3">{exam.description || "Scheduled online examination."}</p>

                  <div className="row g-2 mb-3 text-center">
                    <div className="col-4">
                      <div className="bg-light rounded-3 py-2">
                        <div className="fw-bold">{exam.questionIds?.length || 0}</div>
                        <div className="text-muted" style={{ fontSize: "0.72rem" }}>Questions</div>
                      </div>
                    </div>
                    <div className="col-4">
                      <div className="bg-light rounded-3 py-2">
                        <div className="fw-bold">{exam.totalMarks}</div>
                        <div className="text-muted" style={{ fontSize: "0.72rem" }}>Total Marks</div>
                      </div>
                    </div>
                    <div className="col-4">
                      <div className="bg-light rounded-3 py-2">
                        <div className="fw-bold">{exam.durationMinutes}m</div>
                        <div className="text-muted" style={{ fontSize: "0.72rem" }}>Duration</div>
                      </div>
                    </div>
                  </div>

                  <div className="small text-muted mb-3">
                    Window: {exam.startTime?.replace("T", " ").slice(0, 16)} →{" "}
                    {exam.endTime?.replace("T", " ").slice(0, 16)}
                  </div>

                  <div className="mt-auto">
                    {alreadyDone ? (
                      <button className="btn btn-light border w-100" disabled>
                        Completed — One Attempt Used
                      </button>
                    ) : (
                      <button className="btn btn-primary w-100" onClick={() => startExam(exam)}>
                        Start Examination
                      </button>
                    )}
                  </div>
                </div>
              </div>
            </div>
          );
        })}
        {exams.length === 0 && (
          <div className="col-12">
            <div className="ep-card">
              <div className="ep-card-body text-center py-5 text-muted">
                No examinations have been scheduled yet.
              </div>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
