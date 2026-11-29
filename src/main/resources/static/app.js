const apiUrl = "/api/candidates";
const pageSize = 20;
const searchForm = document.querySelector("#search-form");
const candidateForm = document.querySelector("#candidate-form");
const dialog = document.querySelector("#candidate-dialog");
const candidateRows = document.querySelector("#candidate-rows");
const resultSummary = document.querySelector("#result-summary");
const pageSummary = document.querySelector("#page-summary");
const notice = document.querySelector("#notice");
const formError = document.querySelector("#form-error");

let currentPage = 0;
let totalPages = 0;
let editingCandidateId = null;
let currentCandidates = [];

async function request(url, options) {
  const response = await fetch(url, options);
  if (!response.ok) {
    let message = `Request failed (${response.status})`;
    try {
      const problem = await response.json();
      message = problem.detail || problem.title || message;
      if (problem.errors) {
        message = Object.values(problem.errors).join(" ");
      }
    } catch (error) {
      if (!(error instanceof SyntaxError)) {
        throw error;
      }
    }
    throw new Error(message);
  }
  if (response.status === 204) {
    return null;
  }
  return response.json();
}

function showNotice(message) {
  notice.textContent = message;
  notice.hidden = false;
  notice.scrollIntoView({ behavior: "smooth", block: "nearest" });
}

function hideNotice() {
  notice.hidden = true;
  notice.textContent = "";
}

function statusLabel(status) {
  return status.charAt(0) + status.slice(1).toLowerCase();
}

function appendCell(row, value, className) {
  const cell = document.createElement("td");
  if (className) {
    cell.className = className;
  }
  if (value instanceof Node) {
    cell.append(value);
  } else {
    cell.textContent = value || "—";
  }
  row.append(cell);
  return cell;
}

function renderCandidates(candidates) {
  currentCandidates = candidates;
  candidateRows.replaceChildren();

  if (candidates.length === 0) {
    const row = document.createElement("tr");
    const cell = document.createElement("td");
    cell.colSpan = 6;
    cell.className = "empty-state";
    cell.textContent = "No candidates match these filters. Try a different search or add a candidate.";
    row.append(cell);
    candidateRows.append(row);
    return;
  }

  for (const candidate of candidates) {
    const row = document.createElement("tr");

    const candidateDetails = document.createElement("div");
    const name = document.createElement("span");
    name.className = "candidate-name";
    name.textContent = `${candidate.firstName} ${candidate.lastName}`;
    const email = document.createElement("span");
    email.className = "candidate-email";
    email.textContent = candidate.email;
    candidateDetails.append(name, email);
    appendCell(row, candidateDetails);

    const roleDetails = document.createElement("div");
    roleDetails.textContent = candidate.currentRole;
    if (candidate.skills) {
      const skills = document.createElement("div");
      skills.className = "candidate-skills";
      skills.textContent = candidate.skills;
      roleDetails.append(skills);
    }
    appendCell(row, roleDetails);
    appendCell(row, candidate.location);
    appendCell(row, `${candidate.yearsOfExperience} years`, "experience");

    const badge = document.createElement("span");
    badge.className = `status status-${candidate.status.toLowerCase()}`;
    badge.textContent = statusLabel(candidate.status);
    appendCell(row, badge);

    const actions = document.createElement("div");
    actions.className = "row-actions";
    const edit = document.createElement("button");
    edit.className = "row-action";
    edit.type = "button";
    edit.textContent = "Edit";
    edit.setAttribute("aria-label", `Edit ${candidate.firstName} ${candidate.lastName}`);
    edit.addEventListener("click", () => openEditDialog(candidate.id));
    const remove = document.createElement("button");
    remove.className = "row-action row-action-delete";
    remove.type = "button";
    remove.textContent = "Delete";
    remove.setAttribute("aria-label", `Delete ${candidate.firstName} ${candidate.lastName}`);
    remove.addEventListener("click", () => deleteCandidate(candidate));
    actions.append(edit, remove);
    appendCell(row, actions);

    candidateRows.append(row);
  }
}

async function loadCandidates(page) {
  hideNotice();
  currentPage = page;
  const params = new URLSearchParams();
  for (const [key, value] of new FormData(searchForm).entries()) {
    const normalized = String(value).trim();
    if (normalized) {
      params.set(key, normalized);
    }
  }
  params.set("page", String(currentPage));
  params.set("size", String(pageSize));
  params.set("sort", "lastName,asc");

  resultSummary.textContent = "Loading candidates...";
  candidateRows.replaceChildren();
  const loadingRow = document.createElement("tr");
  const loadingCell = document.createElement("td");
  loadingCell.colSpan = 6;
  loadingCell.className = "empty-state";
  loadingCell.textContent = "Loading candidates...";
  loadingRow.append(loadingCell);
  candidateRows.append(loadingRow);

  try {
    const result = await request(`${apiUrl}?${params.toString()}`);
    totalPages = result.totalPages;
    renderCandidates(result.content);
    resultSummary.textContent = `${result.totalElements} candidate${result.totalElements === 1 ? "" : "s"} found`;
    pageSummary.textContent = `Page ${result.totalPages === 0 ? 0 : result.number + 1} of ${Math.max(result.totalPages, 1)}`;
    document.querySelector("#previous-page").disabled = result.first;
    document.querySelector("#next-page").disabled = result.last || result.totalPages === 0;
  } catch (error) {
    resultSummary.textContent = "Candidates could not be loaded";
    candidateRows.replaceChildren();
    showNotice(error.message);
    document.querySelector("#previous-page").disabled = true;
    document.querySelector("#next-page").disabled = true;
  }
}

function resetForm() {
  candidateForm.reset();
  candidateForm.elements.status.value = "APPLIED";
  editingCandidateId = null;
  formError.hidden = true;
  formError.textContent = "";
  document.querySelector("#dialog-title").textContent = "Add candidate";
  document.querySelector("#save-candidate").textContent = "Save candidate";
}

function openCreateDialog() {
  resetForm();
  dialog.showModal();
  candidateForm.elements.firstName.focus();
}

function openEditDialog(candidateId) {
  const candidate = currentCandidates.find((item) => item.id === candidateId);
  if (!candidate) {
    showNotice("That candidate is no longer on this page. Refresh and try again.");
    return;
  }
  resetForm();
  editingCandidateId = candidateId;
  for (const field of candidateForm.elements) {
    if (field.name && Object.hasOwn(candidate, field.name)) {
      field.value = candidate[field.name] ?? "";
    }
  }
  document.querySelector("#dialog-title").textContent = "Edit candidate";
  document.querySelector("#save-candidate").textContent = "Save changes";
  dialog.showModal();
  candidateForm.elements.firstName.focus();
}

async function saveCandidate(event) {
  event.preventDefault();
  formError.hidden = true;
  const values = Object.fromEntries(new FormData(candidateForm).entries());
  values.yearsOfExperience = Number(values.yearsOfExperience);
  const isEditing = editingCandidateId !== null;
  const url = isEditing ? `${apiUrl}/${editingCandidateId}` : apiUrl;

  try {
    await request(url, {
      method: isEditing ? "PUT" : "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(values)
    });
    dialog.close();
    resetForm();
    await loadCandidates(isEditing ? currentPage : 0);
  } catch (error) {
    formError.textContent = error.message;
    formError.hidden = false;
  }
}

async function deleteCandidate(candidate) {
  const fullName = `${candidate.firstName} ${candidate.lastName}`;
  if (!window.confirm(`Delete ${fullName}? This cannot be undone.`)) {
    return;
  }
  try {
    await request(`${apiUrl}/${candidate.id}`, { method: "DELETE" });
    const pageToLoad = currentCandidates.length === 1 && currentPage > 0
      ? currentPage - 1
      : currentPage;
    await loadCandidates(pageToLoad);
  } catch (error) {
    showNotice(error.message);
  }
}

searchForm.addEventListener("submit", (event) => {
  event.preventDefault();
  loadCandidates(0);
});

document.querySelector("#clear-filters").addEventListener("click", () => {
  searchForm.reset();
  loadCandidates(0);
});

document.querySelector("#new-candidate").addEventListener("click", openCreateDialog);
document.querySelector("#close-dialog").addEventListener("click", () => dialog.close());
document.querySelector("#cancel-dialog").addEventListener("click", () => dialog.close());
candidateForm.addEventListener("submit", saveCandidate);

document.querySelector("#previous-page").addEventListener("click", () => {
  if (currentPage > 0) {
    loadCandidates(currentPage - 1);
  }
});

document.querySelector("#next-page").addEventListener("click", () => {
  if (currentPage + 1 < totalPages) {
    loadCandidates(currentPage + 1);
  }
});

loadCandidates(0);
