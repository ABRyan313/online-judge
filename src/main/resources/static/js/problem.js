let problems = [];
let editingProblemId = null;


// ============================================================
// INITIALIZATION
// ============================================================

document.addEventListener("DOMContentLoaded", () => {

    loadProblems();

    document
        .getElementById("newProblemBtn")
        .addEventListener("click", openCreateModal);

    document
        .getElementById("cancelBtn")
        .addEventListener("click", closeModal);

    document
        .getElementById("saveBtn")
        .addEventListener("click", saveProblem);

    document
        .getElementById("searchInput")
        .addEventListener("input", filterProblems);

    document
        .getElementById("difficultyFilter")
        .addEventListener("change", filterProblems);

    document
        .getElementById("logoutBtn")
        .addEventListener("click", logout);

});


// ============================================================
// LOAD PROBLEMS
// ============================================================

async function loadProblems() {

    const tableBody = document.getElementById("problemTableBody");

    tableBody.innerHTML = `
        <tr>
            <td colspan="6" class="loading">
                Loading problems...
            </td>
        </tr>
    `;

    try {

        const response = await apiFetch("/api/problems");

        if (!response) {
            return;
        }

        if (!response.ok) {
            throw new Error("Failed to load problems");
        }

        problems = await response.json();

        renderProblems(problems);

    } catch (error) {

        console.error("Error loading problems:", error);

        tableBody.innerHTML = `
            <tr>
                <td colspan="6" class="error">
                    Failed to load problems.
                </td>
            </tr>
        `;
    }
}


// ============================================================
// RENDER PROBLEMS
// ============================================================

function renderProblems(problemList) {

    const tableBody =
        document.getElementById("problemTableBody");

    if (!problemList.length) {

        tableBody.innerHTML = `
            <tr>
                <td colspan="6" class="empty">
                    No problems found.
                </td>
            </tr>
        `;

        return;
    }

    tableBody.innerHTML = problemList.map(problem => {

        const difficultyClass =
            problem.difficulty.toLowerCase();

        return `
            <tr>

                <td>${problem.id}</td>

                <td>
                    <strong>${escapeHtml(problem.title)}</strong>
                </td>

                <td>
                    <span class="badge ${difficultyClass}">
                        ${problem.difficulty}
                    </span>
                </td>

                <td>
                    ${problem.timeLimit}
                </td>

                <td>
                    ${problem.memoryLimit}
                </td>

                <td>

                    <button
                        class="action-btn edit"
                        onclick="openEditModal(${problem.id})">
                        Edit
                    </button>

                    <button
                        class="action-btn delete"
                        onclick="deleteProblem(${problem.id})">
                        Delete
                    </button>

                </td>

            </tr>
        `;

    }).join("");
}


// ============================================================
// SEARCH + FILTER
// ============================================================

function filterProblems() {

    const search =
        document
            .getElementById("searchInput")
            .value
            .trim()
            .toLowerCase();

    const difficulty =
        document
            .getElementById("difficultyFilter")
            .value;

    const filteredProblems = problems.filter(problem => {

        const matchesSearch =
            problem.title
                .toLowerCase()
                .includes(search);

        const matchesDifficulty =
            !difficulty ||
            problem.difficulty === difficulty;

        return matchesSearch && matchesDifficulty;

    });

    renderProblems(filteredProblems);
}


// ============================================================
// CREATE MODAL
// ============================================================

function openCreateModal() {

    editingProblemId = null;

    document.getElementById("modalTitle").textContent =
        "Create Problem";

    clearForm();

    document
        .getElementById("problemModal")
        .classList.remove("hidden");
}


// ============================================================
// EDIT MODAL
// ============================================================

function openEditModal(id) {

    const problem =
        problems.find(problem => problem.id === id);

    if (!problem) {
        showError("Problem not found.");
        return;
    }

    editingProblemId = id;

    document.getElementById("modalTitle").textContent =
        "Edit Problem";

    document.getElementById("title").value =
        problem.title;

    document.getElementById("description").value =
        problem.description;

    document.getElementById("difficulty").value =
        problem.difficulty;

    document.getElementById("timeLimit").value =
        problem.timeLimit;

    document.getElementById("memoryLimit").value =
        problem.memoryLimit;

    document
        .getElementById("problemModal")
        .classList.remove("hidden");
}


// ============================================================
// CLOSE MODAL
// ============================================================

function closeModal() {

    document
        .getElementById("problemModal")
        .classList.add("hidden");

    clearForm();

    editingProblemId = null;
}


// ============================================================
// CLEAR FORM
// ============================================================

function clearForm() {

    document.getElementById("title").value = "";

    document.getElementById("description").value = "";

    document.getElementById("difficulty").value = "EASY";

    document.getElementById("timeLimit").value = "";

    document.getElementById("memoryLimit").value = "";
}


// ============================================================
// CREATE / UPDATE
// ============================================================

async function saveProblem() {

    const title =
        document.getElementById("title").value.trim();

    const description =
        document.getElementById("description").value.trim();

    const difficulty =
        document.getElementById("difficulty").value;

    const timeLimit =
        Number(document.getElementById("timeLimit").value);

    const memoryLimit =
        Number(document.getElementById("memoryLimit").value);


    // -----------------------------
    // Client-side validation
    // -----------------------------

    if (!title) {
        showError("Title is required.");
        return;
    }

    if (!description) {
        showError("Description is required.");
        return;
    }

    if (!timeLimit || timeLimit <= 0) {
        showError("Time limit must be greater than 0.");
        return;
    }

    if (!memoryLimit || memoryLimit <= 0) {
        showError("Memory limit must be greater than 0.");
        return;
    }


    const problem = {
        title,
        description,
        difficulty,
        timeLimit,
        memoryLimit
    };


    const isEditing =
        editingProblemId !== null;


    const url = isEditing
        ? `/api/admin/problems/${editingProblemId}`
        : "/api/admin/problems";


    const method =
        isEditing ? "PUT" : "POST";


    try {

        const response = await apiFetch(url, {

            method,

            body: JSON.stringify(problem)

        });


        if (!response) {
            return;
        }


        if (!response.ok) {

            const data =
                await response.json().catch(() => null);

            throw new Error(
                data?.error ||
                `Failed to ${isEditing ? "update" : "create"} problem`
            );
        }


        closeModal();

        await loadProblems();

        showSuccess(
            isEditing
                ? "Problem updated successfully."
                : "Problem created successfully."
        );

    } catch (error) {

        console.error("Error saving problem:", error);

        showError(error.message);

    }
}


// ============================================================
// DELETE
// ============================================================

async function deleteProblem(id) {

    const problem =
        problems.find(problem => problem.id === id);

    if (!problem) {
        showError("Problem not found.");
        return;
    }


    const confirmed =
        confirm(
            `Are you sure you want to delete "${problem.title}"?`
        );


    if (!confirmed) {
        return;
    }


    try {

        const response =
            await apiFetch(`/api/admin/problems/${id}`, {

                method: "DELETE"

            });


        if (!response) {
            return;
        }


        if (!response.ok) {

            const data =
                await response.json().catch(() => null);

            throw new Error(
                data?.error ||
                "Failed to delete problem"
            );
        }


        await loadProblems();

        showSuccess(
            "Problem deleted successfully."
        );

    } catch (error) {

        console.error(
            "Error deleting problem:",
            error
        );

        showError(error.message);

    }
}

function goHome() {
    window.location.href = "/";
}


// ============================================================
// LOGOUT
// ============================================================

function logout() {

    clearToken();

    window.location.href =
        "/admin";
}


// ============================================================
// HTML ESCAPE
// ============================================================

function escapeHtml(value) {

    const div =
        document.createElement("div");

    div.textContent = value ?? "";

    return div.innerHTML;
}


// ============================================================
// NOTIFICATIONS
// ============================================================

function showSuccess(message) {

    showNotification(
        message,
        "success"
    );
}


function showError(message) {

    showNotification(
        message,
        "error"
    );
}


function showNotification(message, type) {

    let container =
        document.getElementById("notificationContainer");


    if (!container) {

        container =
            document.createElement("div");

        container.id =
            "notificationContainer";

        document.body.appendChild(container);
    }


    const notification =
        document.createElement("div");

    notification.className =
        `notification ${type}`;

    notification.textContent =
        message;


    container.appendChild(notification);


    setTimeout(() => {

        notification.classList.add("hide");

        setTimeout(() => {
            notification.remove();
        }, 300);

    }, 3000);
}