import React, { useEffect, useState } from "react";
import { apiRequest } from "../api.js";

function toLocalInput(date) {
  const pad = (n) => String(n).padStart(2, "0");
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}`;
}

export default function ExamsPage() {
  const now = new Date();
  const nextWeek = new Date(now.getTime() + 7 * 24 * 60 * 60 * 1000);

  const [exams, setExams] = useState([]);
  const [questions, setQuestions] = useState([]);
  const [title, setTitle] = useState("60-Question CS Fundamentals Exam");
  const [subject, setSubject] = useState("Computer Science");
  const [description, setDescription] = useState("60 MCQs, 60 minutes duration");
  const [startTime, setStartTime] = useState(toLocalInput(now));
  const [endTime, setEndTime] = useState(toLocalInput(nextWeek));
  const [durationMinutes, setDurationMinutes] = useState(60);
  const [selectedIds, setSelectedIds] = useState([]);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  async function loadData() {
    try {
      const [examData, qData] = await Promise.all([
        apiRequest("/api/exams"),
        apiRequest("/api/questions")
      ]);
      setExams(examData);
      setQuestions(qData);
    } catch (err) {
      setError(err.message);
    }
  }

  useEffect(() => {
    loadData();
  }, []);

  function toggleQuestion(id) {
    setSelectedIds((prev) =>
      prev.includes(id) ? prev.filter((item) => item !== id) : [...prev, id]
    );
  }

  function selectFirst60Mcqs() {
    const ids = questions
      .filter((q) => q.questionType === "MCQ")
      .slice(0, 60)
      .map((q) => q.id);
    setSelectedIds(ids);
    setDurationMinutes(60);
    setMessage(`Selected ${ids.length} MCQ questions for a 60-minute exam.`);
  }

  async function handleCreate(e) {
    e.preventDefault();
    setMessage("");
    setError("");
    try {
      const totalMarks = questions
        .filter((q) => selectedIds.includes(q.id))
        .reduce((sum, q) => sum + (q.marks || 1), 0);

      await apiRequest("/api/exams", {
        method: "POST",
        body: JSON.stringify({
          title,
          subject,
          description,
          startTime: startTime.length === 16 ? `${startTime}:00` : startTime,
          endTime: endTime.length === 16 ? `${endTime}:00` : endTime,
          durationMinutes: Number(durationMinutes),
          totalMarks,
          questionIds: selectedIds
        })
      });
      setMessage("Exam created and scheduled successfully!");
      setSelectedIds([]);
      loadData();
    } catch (err) {
      setError(err.message);
    }
  }

  async function handleDelete(id) {
    if (!window.confirm("Delete this exam?")) return;
    try {
      await apiRequest(`/api/exams/${id}`, { method: "DELETE" });
      loadData();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div>
      <div className="mb-4">
        <h4 className="fw-bold mb-1">Exam Creation &amp; Scheduling</h4>
        <p className="text-muted small mb-0">Configure exam windows, durations, and attach questions from the bank.</p>
      </div>

      {message && <div className="alert alert-success py-2 small rounded-3">{message}</div>}
      {error && <div className="alert alert-danger py-2 small rounded-3">{error}</div>}

      <div className="ep-card mb-4">
        <div className="ep-card-header flex-wrap">
          <span>Schedule New Examination</span>
          <button type="button" className="btn btn-sm btn-success" onClick={selectFirst60Mcqs}>
            Select 60 Sample MCQs (60 Min Case Study)
          </button>
        </div>
        <div className="ep-card-body">
          <form onSubmit={handleCreate}>
            <div className="row g-3">
              <div className="col-md-6">
                <label className="form-label">Exam Title</label>
                <input className="form-control" value={title} onChange={(e) => setTitle(e.target.value)} required />
              </div>
              <div className="col-md-3">
                <label className="form-label">Subject</label>
                <input className="form-control" value={subject} onChange={(e) => setSubject(e.target.value)} />
              </div>
              <div className="col-md-3">
                <label className="form-label">Duration (minutes)</label>
                <input type="number" min="1" className="form-control" value={durationMinutes} onChange={(e) => setDurationMinutes(e.target.value)} required />
              </div>
              <div className="col-md-6">
                <label className="form-label">Start Time</label>
                <input type="datetime-local" className="form-control" value={startTime} onChange={(e) => setStartTime(e.target.value)} required />
              </div>
              <div className="col-md-6">
                <label className="form-label">End Time</label>
                <input type="datetime-local" className="form-control" value={endTime} onChange={(e) => setEndTime(e.target.value)} required />
              </div>
              <div className="col-12">
                <label className="form-label">Description</label>
                <input className="form-control" value={description} onChange={(e) => setDescription(e.target.value)} />
              </div>
            </div>

            <div className="mt-4">
              <div className="d-flex justify-content-between align-items-center mb-2">
                <label className="form-label mb-0">Attach Questions</label>
                <div className="d-flex gap-2 align-items-center">
                  <span className="ep-badge ep-badge-indigo">{selectedIds.length} selected</span>
                  {selectedIds.length > 0 && (
                    <button type="button" className="btn btn-link btn-sm p-0 text-decoration-none" onClick={() => setSelectedIds([])}>
                      Clear
                    </button>
                  )}
                </div>
              </div>
              <div className="border rounded-3 p-2 bg-light" style={{ maxHeight: "230px", overflowY: "auto" }}>
                {questions.map((q) => (
                  <label
                    className={`d-flex align-items-start gap-2 p-2 rounded-2 mb-1 small ${
                      selectedIds.includes(q.id) ? "bg-white border border-primary-subtle" : ""
                    }`}
                    style={{ cursor: "pointer" }}
                    key={q.id}
                  >
                    <input
                      className="form-check-input mt-1 flex-shrink-0"
                      type="checkbox"
                      checked={selectedIds.includes(q.id)}
                      onChange={() => toggleQuestion(q.id)}
                    />
                    <span>
                      <span className={`ep-badge me-1 ${q.questionType === "MCQ" ? "ep-badge-indigo" : "ep-badge-amber"}`}>
                        {q.questionType}
                      </span>
                      <strong>#{q.id}</strong> ({q.subject}, {q.marks}m): {q.questionText}
                    </span>
                  </label>
                ))}
              </div>
            </div>

            <button className="btn btn-primary px-4 mt-4" type="submit">
              Create &amp; Schedule Exam
            </button>
          </form>
        </div>
      </div>

      <div className="ep-card overflow-hidden">
        <div className="ep-card-header">
          <span>Scheduled Exams ({exams.length})</span>
        </div>
        <div className="table-responsive">
          <table className="table ep-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>Exam Title</th>
                <th>Subject</th>
                <th>Questions</th>
                <th>Marks</th>
                <th>Duration</th>
                <th>Schedule Window</th>
                <th className="text-end">Action</th>
              </tr>
            </thead>
            <tbody>
              {exams.map((exam) => (
                <tr key={exam.id}>
                  <td className="text-muted">#{exam.id}</td>
                  <td className="fw-semibold">{exam.title}</td>
                  <td><span className="ep-badge ep-badge-slate">{exam.subject}</span></td>
                  <td>{exam.questionIds?.length || 0}</td>
                  <td>{exam.totalMarks}</td>
                  <td><span className="ep-badge ep-badge-indigo">{exam.durationMinutes} min</span></td>
                  <td className="small text-muted">
                    {exam.startTime?.replace("T", " ").slice(0, 16)} →{" "}
                    {exam.endTime?.replace("T", " ").slice(0, 16)}
                  </td>
                  <td className="text-end">
                    <button className="btn btn-sm btn-outline-danger" onClick={() => handleDelete(exam.id)}>
                      Delete
                    </button>
                  </td>
                </tr>
              ))}
              {exams.length === 0 && (
                <tr>
                  <td colSpan="8" className="text-center text-muted py-4">
                    No exams scheduled yet.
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
