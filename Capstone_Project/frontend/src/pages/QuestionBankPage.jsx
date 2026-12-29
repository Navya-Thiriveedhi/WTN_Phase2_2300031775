import React, { useEffect, useState } from "react";
import { apiRequest } from "../api.js";

const EMPTY_FORM = {
  questionText: "",
  subject: "Java",
  questionType: "MCQ",
  optionA: "",
  optionB: "",
  optionC: "",
  optionD: "",
  correctOption: "A",
  marks: 1
};

export default function QuestionBankPage() {
  const [questions, setQuestions] = useState([]);
  const [form, setForm] = useState(EMPTY_FORM);
  const [editingId, setEditingId] = useState(null);
  const [filterType, setFilterType] = useState("ALL");
  const [search, setSearch] = useState("");
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  async function loadQuestions() {
    try {
      const data = await apiRequest("/api/questions");
      setQuestions(data);
    } catch (err) {
      setError(err.message);
    }
  }

  useEffect(() => {
    loadQuestions();
  }, []);

  function updateField(key, value) {
    setForm((prev) => ({ ...prev, [key]: value }));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setMessage("");
    setError("");
    try {
      const payload = { ...form, marks: Number(form.marks) };
      if (editingId) {
        await apiRequest(`/api/questions/${editingId}`, {
          method: "PUT",
          body: JSON.stringify(payload)
        });
        setMessage("Question updated successfully.");
      } else {
        await apiRequest("/api/questions", {
          method: "POST",
          body: JSON.stringify(payload)
        });
        setMessage("Question added to the bank.");
      }
      setForm(EMPTY_FORM);
      setEditingId(null);
      loadQuestions();
    } catch (err) {
      setError(err.message);
    }
  }

  function startEdit(q) {
    setEditingId(q.id);
    setForm({
      questionText: q.questionText || "",
      subject: q.subject || "Java",
      questionType: q.questionType || "MCQ",
      optionA: q.optionA || "",
      optionB: q.optionB || "",
      optionC: q.optionC || "",
      optionD: q.optionD || "",
      correctOption: q.correctOption || "A",
      marks: q.marks || 1
    });
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  async function handleDelete(id) {
    if (!window.confirm("Delete this question?")) return;
    try {
      await apiRequest(`/api/questions/${id}`, { method: "DELETE" });
      setMessage("Question deleted.");
      loadQuestions();
    } catch (err) {
      setError(err.message);
    }
  }

  const mcqCount = questions.filter((q) => q.questionType === "MCQ").length;
  const progCount = questions.filter((q) => q.questionType === "PROGRAMMING").length;

  const filtered = questions.filter((q) => {
    const matchType = filterType === "ALL" || q.questionType === filterType;
    const term = search.trim().toLowerCase();
    const matchText =
      !term ||
      q.questionText?.toLowerCase().includes(term) ||
      q.subject?.toLowerCase().includes(term);
    return matchType && matchText;
  });

  return (
    <div>
      <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
        <div>
          <h4 className="fw-bold mb-1">Question Bank Management</h4>
          <p className="text-muted small mb-0">Create and maintain objective MCQs and programming prompts.</p>
        </div>
        <div className="d-flex gap-2">
          <span className="ep-badge ep-badge-slate">Total: {questions.length}</span>
          <span className="ep-badge ep-badge-indigo">MCQs: {mcqCount}</span>
          <span className="ep-badge ep-badge-amber">Programming: {progCount}</span>
        </div>
      </div>

      {message && <div className="alert alert-success py-2 small rounded-3">{message}</div>}
      {error && <div className="alert alert-danger py-2 small rounded-3">{error}</div>}

      <div className="ep-card mb-4">
        <div className="ep-card-header">
          <span>{editingId ? `Edit Question #${editingId}` : "Add New Question"}</span>
          {editingId && <span className="ep-badge ep-badge-amber">Editing Mode</span>}
        </div>
        <div className="ep-card-body">
          <form onSubmit={handleSubmit}>
            <div className="row g-3">
              <div className="col-md-4">
                <label className="form-label">Question Type</label>
                <select
                  className="form-select"
                  value={form.questionType}
                  onChange={(e) => {
                    const type = e.target.value;
                    setForm((prev) => ({
                      ...prev,
                      questionType: type,
                      marks: type === "PROGRAMMING" ? 10 : 1
                    }));
                  }}
                >
                  <option value="MCQ">Multiple Choice (MCQ)</option>
                  <option value="PROGRAMMING">Programming (Manual Grading)</option>
                </select>
              </div>
              <div className="col-md-4">
                <label className="form-label">Subject</label>
                <input
                  className="form-control"
                  value={form.subject}
                  onChange={(e) => updateField("subject", e.target.value)}
                  required
                />
              </div>
              <div className="col-md-4">
                <label className="form-label">Marks</label>
                <input
                  type="number"
                  min="1"
                  className="form-control"
                  value={form.marks}
                  onChange={(e) => updateField("marks", e.target.value)}
                  required
                />
              </div>
              <div className="col-12">
                <label className="form-label">Question Prompt</label>
                <textarea
                  className="form-control"
                  rows="2"
                  placeholder="Enter a clear, unambiguous question..."
                  value={form.questionText}
                  onChange={(e) => updateField("questionText", e.target.value)}
                  required
                />
              </div>

              {form.questionType === "MCQ" && (
                <>
                  <div className="col-md-6">
                    <label className="form-label">Option A</label>
                    <input className="form-control" value={form.optionA} onChange={(e) => updateField("optionA", e.target.value)} required />
                  </div>
                  <div className="col-md-6">
                    <label className="form-label">Option B</label>
                    <input className="form-control" value={form.optionB} onChange={(e) => updateField("optionB", e.target.value)} required />
                  </div>
                  <div className="col-md-6">
                    <label className="form-label">Option C</label>
                    <input className="form-control" value={form.optionC} onChange={(e) => updateField("optionC", e.target.value)} required />
                  </div>
                  <div className="col-md-6">
                    <label className="form-label">Option D</label>
                    <input className="form-control" value={form.optionD} onChange={(e) => updateField("optionD", e.target.value)} required />
                  </div>
                  <div className="col-md-4">
                    <label className="form-label">Correct Option (server-only)</label>
                    <select className="form-select" value={form.correctOption} onChange={(e) => updateField("correctOption", e.target.value)}>
                      <option value="A">Option A</option>
                      <option value="B">Option B</option>
                      <option value="C">Option C</option>
                      <option value="D">Option D</option>
                    </select>
                  </div>
                </>
              )}
            </div>

            <div className="mt-4 d-flex gap-2">
              <button className="btn btn-primary px-4" type="submit">
                {editingId ? "Save Changes" : "Add Question"}
              </button>
              {editingId && (
                <button
                  type="button"
                  className="btn btn-light border"
                  onClick={() => {
                    setEditingId(null);
                    setForm(EMPTY_FORM);
                  }}
                >
                  Cancel
                </button>
              )}
            </div>
          </form>
        </div>
      </div>

      <div className="ep-card overflow-hidden">
        <div className="ep-card-header flex-wrap">
          <span>Questions ({filtered.length})</span>
          <div className="d-flex flex-wrap gap-2 align-items-center">
            <input
              type="search"
              className="form-control form-control-sm"
              style={{ width: 220 }}
              placeholder="Search question or subject..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
            <div className="btn-group btn-group-sm">
              {["ALL", "MCQ", "PROGRAMMING"].map((t) => (
                <button
                  key={t}
                  type="button"
                  className={`btn ${filterType === t ? "btn-primary" : "btn-light border"}`}
                  onClick={() => setFilterType(t)}
                >
                  {t === "ALL" ? "All" : t === "MCQ" ? "MCQ" : "Programming"}
                </button>
              ))}
            </div>
          </div>
        </div>
        <div className="table-responsive">
          <table className="table ep-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>Type</th>
                <th>Subject</th>
                <th>Question</th>
                <th>Key</th>
                <th>Marks</th>
                <th className="text-end">Actions</th>
              </tr>
            </thead>
            <tbody>
              {filtered.map((q) => (
                <tr key={q.id}>
                  <td className="text-muted">#{q.id}</td>
                  <td>
                    <span className={`ep-badge ${q.questionType === "MCQ" ? "ep-badge-indigo" : "ep-badge-amber"}`}>
                      {q.questionType}
                    </span>
                  </td>
                  <td><span className="ep-badge ep-badge-slate">{q.subject}</span></td>
                  <td style={{ maxWidth: 420 }}>{q.questionText}</td>
                  <td className="fw-semibold">{q.questionType === "MCQ" ? q.correctOption : "Manual"}</td>
                  <td>{q.marks}</td>
                  <td className="text-end text-nowrap">
                    <button className="btn btn-sm btn-outline-primary me-1" onClick={() => startEdit(q)}>
                      Edit
                    </button>
                    <button className="btn btn-sm btn-outline-danger" onClick={() => handleDelete(q.id)}>
                      Delete
                    </button>
                  </td>
                </tr>
              ))}
              {filtered.length === 0 && (
                <tr>
                  <td colSpan="7" className="text-center text-muted py-4">
                    No matching questions found.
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
