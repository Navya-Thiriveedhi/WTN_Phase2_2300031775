import React, { useEffect, useRef, useState } from "react";
import { apiRequest } from "../api.js";
import { IconClock } from "../components/Icons.jsx";

// Online exam runner with live countdown timer, question navigator, and auto-submit
export default function TakeExamPage({ exam, attempt, onFinish }) {
  const [questions, setQuestions] = useState([]);
  const [answers, setAnswers] = useState({});
  const [secondsLeft, setSecondsLeft] = useState((exam.durationMinutes || 60) * 60);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const submittedRef = useRef(false);

  useEffect(() => {
    async function load() {
      try {
        // Student-safe endpoint: correct answers are NEVER returned
        const data = await apiRequest(`/api/exams/${exam.id}/questions`);
        setQuestions(data);
      } catch (err) {
        setError(err.message);
      }
    }
    load();
  }, [exam.id]);

  // Countdown timer
  useEffect(() => {
    const timer = setInterval(() => {
      setSecondsLeft((prev) => {
        if (prev <= 1) {
          clearInterval(timer);
          if (!submittedRef.current) {
            handleSubmit(true);
          }
          return 0;
        }
        return prev - 1;
      });
    }, 1000);
    return () => clearInterval(timer);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [questions]);

  function setMcqAnswer(questionId, option) {
    setAnswers((prev) => ({
      ...prev,
      [questionId]: { questionId, selectedOption: option, codeAnswer: "" }
    }));
  }

  function setCodeAnswer(questionId, code) {
    setAnswers((prev) => ({
      ...prev,
      [questionId]: { questionId, selectedOption: "", codeAnswer: code }
    }));
  }

  function scrollToQuestion(id) {
    const el = document.getElementById(`question-card-${id}`);
    if (el) el.scrollIntoView({ behavior: "smooth", block: "center" });
  }

  async function handleSubmit(isAuto = false) {
    if (submittedRef.current) return;
    if (!isAuto && !window.confirm("Submit your exam now? You cannot re-attempt.")) return;

    submittedRef.current = true;
    setSubmitting(true);
    setError("");
    try {
      const payload = questions.map((q) => ({
        questionId: q.id,
        selectedOption: answers[q.id]?.selectedOption || null,
        codeAnswer: answers[q.id]?.codeAnswer || ""
      }));
      const res = await apiRequest(`/api/assessments/${attempt.id}/submit`, {
        method: "POST",
        body: JSON.stringify(payload)
      });
      onFinish(res, isAuto);
    } catch (err) {
      submittedRef.current = false;
      setSubmitting(false);
      setError(err.message);
    }
  }

  const mins = String(Math.floor(secondsLeft / 60)).padStart(2, "0");
  const secs = String(secondsLeft % 60).padStart(2, "0");
  const isAnswered = (qId) => {
    const a = answers[qId];
    return Boolean(a && (a.selectedOption || (a.codeAnswer && a.codeAnswer.trim().length > 0)));
  };
  const answeredCount = questions.filter((q) => isAnswered(q.id)).length;
  const pct = questions.length > 0 ? Math.round((answeredCount / questions.length) * 100) : 0;
  const timerClass = secondsLeft < 300 ? "danger" : secondsLeft < 600 ? "warn" : "";

  return (
    <div>
      {/* Sticky Exam Status Bar */}
      <div className="ep-card mb-3 sticky-top" style={{ top: "74px", zIndex: 20 }}>
        <div className="ep-card-body py-3">
          <div className="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-2">
            <div>
              <h5 className="fw-bold mb-0">{exam.title}</h5>
              <small className="text-muted">
                Answered {answeredCount} of {questions.length} questions ({pct}%)
              </small>
            </div>
            <div className="d-flex align-items-center gap-2">
              <span className={`ep-timer ${timerClass}`}>
                <IconClock size={16} /> {mins}:{secs}
              </span>
              <button
                className="btn btn-success px-3"
                onClick={() => handleSubmit(false)}
                disabled={submitting}
              >
                {submitting ? "Submitting..." : "Submit Exam"}
              </button>
            </div>
          </div>
          <div className="progress" style={{ height: 6, borderRadius: 999 }}>
            <div
              className="progress-bar"
              style={{ width: `${pct}%`, background: "#4f46e5", transition: "width 0.2s ease" }}
            />
          </div>
        </div>
      </div>

      {error && <div className="alert alert-danger py-2 small rounded-3">{error}</div>}

      <div className="row g-3">
        {/* Questions Column */}
        <div className="col-lg-9">
          {questions.map((q, index) => (
            <div className="ep-card mb-3" key={q.id} id={`question-card-${q.id}`}>
              <div className="ep-card-body">
                <div className="d-flex justify-content-between align-items-start gap-2 mb-3">
                  <div className="fw-semibold" style={{ fontSize: "0.98rem", lineHeight: 1.5 }}>
                    <span className="text-primary fw-bold me-2">Q{index + 1}.</span>
                    {q.questionText}
                  </div>
                  <span className="ep-badge ep-badge-slate flex-shrink-0">{q.marks}m</span>
                </div>

                {q.questionType === "MCQ" ? (
                  <div>
                    {["A", "B", "C", "D"].map((opt) => {
                      const selected = answers[q.id]?.selectedOption === opt;
                      return (
                        <div
                          key={opt}
                          className={`ep-option-card ${selected ? "selected" : ""}`}
                          onClick={() => setMcqAnswer(q.id, opt)}
                          role="radio"
                          aria-checked={selected}
                          tabIndex={0}
                          onKeyDown={(e) => {
                            if (e.key === "Enter" || e.key === " ") {
                              e.preventDefault();
                              setMcqAnswer(q.id, opt);
                            }
                          }}
                        >
                          <div className="ep-option-key">{opt}</div>
                          <div className="small fw-medium">{q[`option${opt}`]}</div>
                        </div>
                      );
                    })}
                  </div>
                ) : (
                  <div>
                    <label className="form-label small text-muted">
                      Write your code / answer below (faculty grades manually; code is not executed):
                    </label>
                    <textarea
                      className="form-control font-mono-code"
                      rows="7"
                      placeholder="// Write your solution here..."
                      value={answers[q.id]?.codeAnswer || ""}
                      onChange={(e) => setCodeAnswer(q.id, e.target.value)}
                    />
                  </div>
                )}
              </div>
            </div>
          ))}

          {questions.length > 0 && (
            <div className="ep-card mb-4">
              <div className="ep-card-body d-flex flex-wrap justify-content-between align-items-center gap-2">
                <div className="small text-muted">
                  Completed <strong>{answeredCount} / {questions.length}</strong> questions. Double-check before submitting.
                </div>
                <button
                  className="btn btn-success px-4"
                  onClick={() => handleSubmit(false)}
                  disabled={submitting}
                >
                  {submitting ? "Submitting..." : "Finish & Submit Exam"}
                </button>
              </div>
            </div>
          )}
        </div>

        {/* Question Navigator Sidebar */}
        <div className="col-lg-3">
          <div className="ep-card sticky-top" style={{ top: "184px" }}>
            <div className="ep-card-header">
              <span>Question Navigator</span>
            </div>
            <div className="ep-card-body">
              <div className="d-flex flex-wrap gap-2 mb-3">
                {questions.map((q, index) => (
                  <button
                    key={q.id}
                    type="button"
                    className={`ep-q-dot ${isAnswered(q.id) ? "answered" : ""}`}
                    onClick={() => scrollToQuestion(q.id)}
                  >
                    {index + 1}
                  </button>
                ))}
              </div>
              <div className="d-flex gap-3 small text-muted">
                <span className="d-inline-flex align-items-center gap-1">
                  <span style={{ width: 10, height: 10, borderRadius: 3, background: "#4f46e5", display: "inline-block" }} />
                  Answered
                </span>
                <span className="d-inline-flex align-items-center gap-1">
                  <span style={{ width: 10, height: 10, borderRadius: 3, border: "1px solid #cbd5e1", display: "inline-block" }} />
                  Unanswered
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
