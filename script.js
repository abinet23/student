// Load students on page load
document.addEventListener("DOMContentLoaded", () => {
  loadStudents();
});

// Load all students
function loadStudents() {
  fetch("students?action=list")
    .then((response) => response.text())
    .then((data) => {
      document.getElementById("studentTableBody").innerHTML = data;
      parseStudentsFromTable();
      resetSortIcons();
    })
    .catch((error) => {
      console.error("Error loading students:", error);
      alert("Error loading students. Please try again.");
    });
}

function parseStudentsFromTable() {
  studentsData = [];
  const rows = document.querySelectorAll("#studentTableBody tr");

  rows.forEach((row) => {
    const cells = row.cells;
    if (cells.length > 0) {
      studentsData.push({
        id: Number.parseInt(cells[0].textContent) || 0,
        firstname: cells[1].textContent.trim(),
        lastname: cells[2].textContent.trim(),
        dob: cells[3].textContent.trim(),
        email: cells[4].textContent.trim(),
        phone: cells[5].textContent.trim(),
        gender: cells[6].textContent.trim(),
        age: Number.parseInt(cells[7].textContent) || 0,
        photo: cells[8].innerHTML,
        attachment: cells[9].innerHTML,
        actions: cells[10].innerHTML,
      });
    }
  });
}

function sortTable(column) {
  if (currentSortColumn === column) {
    currentSortOrder = currentSortOrder === "asc" ? "desc" : "asc";
  } else {
    currentSortColumn = column;
    currentSortOrder = "asc";
  }

  studentsData.sort((a, b) => {
    let valueA = a[column];
    let valueB = b[column];

    if (column === "id" || column === "age") {
      valueA = Number.parseInt(valueA) || 0;
      valueB = Number.parseInt(valueB) || 0;
    } else {
      valueA = valueA.toString().toLowerCase();
      valueB = valueB.toString().toLowerCase();
    }

    if (currentSortOrder === "asc") {
      return valueA > valueB ? 1 : valueA < valueB ? -1 : 0;
    } else {
      return valueA < valueB ? 1 : valueA > valueB ? -1 : 0;
    }
  });

  renderSortedTable();
  updateSortIcons();
}

function renderSortedTable() {
  const tbody = document.getElementById("studentTableBody");
  tbody.innerHTML = "";

  studentsData.forEach((student) => {
    const row = tbody.insertRow();
    row.innerHTML = `
      <td>${student.id}</td>
      <td>${student.firstname}</td>
      <td>${student.lastname}</td>
      <td>${student.dob}</td>
      <td>${student.email}</td>
      <td>${student.phone}</td>
      <td>${student.gender}</td>
      <td>${student.age}</td>
      <td>${student.photo}</td>
      <td>${student.attachment}</td>
      <td class="action-buttons-td">
        <button class="btn-edit" onclick="editStudent(${student.id})">Edit</button>
        <button class="btn-delete" onclick="deleteStudent(${student.id})">Delete</button>
      </td>
    `;
  });
}

function updateSortIcons() {
  resetSortIcons();

  const icon = document.getElementById("sort-" + currentSortColumn);
  if (icon) {
    icon.className = "sort-icon " + currentSortOrder;
  }
}

function resetSortIcons() {
  document.querySelectorAll(".sort-icon").forEach((icon) => {
    icon.className = "sort-icon";
  });
}

// Search students
function searchStudents() {
  const keyword = document.getElementById("searchInput").value.trim();

  if (keyword === "") {
    loadStudents();
    return;
  }

  fetch("students?action=search&keyword=" + encodeURIComponent(keyword))
    .then((response) => response.text())
    .then((data) => {
      document.getElementById("studentTableBody").innerHTML = data;
      parseStudentsFromTable();
      resetSortIcons();
    })
    .catch((error) => {
      console.error("Error searching students:", error);
      alert("Error searching students. Please try again.");
    });
}

// Show add modal
function showAddModal() {
  document.getElementById("modalTitle").textContent = "Add New Student";
  document.getElementById("studentForm").reset();
  document.getElementById("studentId").value = "";
  document.getElementById("photoPath").value = "";
  document.getElementById("attachmentPath").value = "";
  document.getElementById("photoPreview").innerHTML = "";
  document.getElementById("attachmentPreview").innerHTML = "";
  isUploadingFile = false;
  document.getElementById("studentModal").style.display = "block";
}

// Edit student
function editStudent(id) {
  fetch("students?action=get&id=" + id)
    .then((response) => response.text())
    .then((data) => {
      const parser = new DOMParser();
      const xmlDoc = parser.parseFromString(data, "text/xml");

      document.getElementById("modalTitle").textContent = "Edit Student";
      document.getElementById("studentId").value = xmlDoc.getElementsByTagName("id")[0].textContent;
      document.getElementById("firstname").value = xmlDoc.getElementsByTagName("firstname")[0].textContent;
      document.getElementById("lastname").value = xmlDoc.getElementsByTagName("lastname")[0].textContent;
      document.getElementById("dateOfBirth").value = xmlDoc.getElementsByTagName("dateOfBirth")[0].textContent;
      document.getElementById("email").value = xmlDoc.getElementsByTagName("email")[0].textContent;
      document.getElementById("phone").value = xmlDoc.getElementsByTagName("phone")[0].textContent;
      document.getElementById("gender").value = xmlDoc.getElementsByTagName("gender")[0].textContent;
      document.getElementById("age").value = xmlDoc.getElementsByTagName("age")[0].textContent;

      const photoPath = xmlDoc.getElementsByTagName("photoPath")[0].textContent;
      const attachmentPath = xmlDoc.getElementsByTagName("attachmentPath")[0].textContent;

      document.getElementById("photoPath").value = photoPath;
      document.getElementById("attachmentPath").value = attachmentPath;

      if (photoPath) {
        document.getElementById("photoPreview").innerHTML = "Current photo: " + photoPath;
      }
      if (attachmentPath) {
        document.getElementById("attachmentPreview").innerHTML = "Current attachment: " + attachmentPath;
      }

      document.getElementById("studentModal").style.display = "block";
    })
    .catch((error) => {
      console.error("Error loading student:", error);
      alert("Error loading student data. Please try again.");
    });
}

// Delete student
function deleteStudent(id) {
  if (confirm("Are you sure you want to delete this student?")) {
    fetch("students?action=delete&id=" + id)
      .then((response) => response.text())
      .then((data) => {
        if (data === "success") {
          alert("Student deleted successfully!");
          loadStudents();
        } else {
          alert("Error deleting student. Please try again.");
        }
      })
      .catch((error) => {
        console.error("Error deleting student:", error);
        alert("Error deleting student. Please try again.");
      });
  }
}

// Save student (add or update)
function saveStudent(event) {
  event.preventDefault();

  if (isUploadingFile) {
    alert("Please wait for file upload to complete before saving");
    return;
  }

  const firstname = document.getElementById("firstname").value.trim();
  const lastname = document.getElementById("lastname").value.trim();
  const dateOfBirth = document.getElementById("dateOfBirth").value;
  const email = document.getElementById("email").value.trim();

  if (!firstname) {
    alert("First name is required");
    return;
  }
  if (!lastname) {
    alert("Last name is required");
    return;
  }
  if (!dateOfBirth) {
    alert("Date of birth is required");
    return;
  }
  if (!email) {
    alert("Email is required");
    return;
  }

  const id = document.getElementById("studentId").value;
  const action = id ? "update" : "add";

  const photoPath = document.getElementById("photoPath").value;
  const attachmentPath = document.getElementById("attachmentPath").value;

  const formData = new FormData();
  formData.append("action", action);
  if (id) formData.append("id", id);
  formData.append("firstname", firstname);
  formData.append("lastname", lastname);
  formData.append("dateOfBirth", dateOfBirth);
  formData.append("email", email);
  formData.append("phone", document.getElementById("phone").value);
  formData.append("gender", document.getElementById("gender").value);
  formData.append("photoPath", photoPath);
  formData.append("attachmentPath", attachmentPath);

  fetch("students", {
    method: "POST",
    body: formData,
  })
    .then((response) => {
      return response.text();
    })
    .then((data) => {
      if (data === "success") {
        alert("Student saved successfully!");
        closeModal();
        loadStudents();
      } else if (data.startsWith("error:")) {
        alert("Error: " + data.substring(6));
      } else {
        alert("Error saving student. Please try again.");
      }
    })
    .catch((error) => {
      console.error("Error saving student:", error);
      alert("Error saving student. Please try again.");
    });
}

// Close modal
function closeModal() {
  document.getElementById("studentModal").style.display = "none";
}

// Calculate age from date of birth
  function calculateAge() {
      const dobInput = document.getElementById('dob');
      const warningDiv = document.getElementById('ageWarning');
      const dob = new Date(dobInput.value);
      const today = new Date();
      let age = today.getFullYear() - dob.getFullYear();
      const monthDiff = today.getMonth() - dob.getMonth();

      if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < dob.getDate())) {
          age--;
      }

      if (age < 18) {
          warningDiv.innerHTML = `Age: ${age} - Must be at least 18 years old.`;
          return age;
      } else {
          warningDiv.innerHTML = `Age: ${age}`;
      }
      return age;
  }

// Handle file selection and upload
function handleFileSelect(input, fileType) {
  const file = input.files[0];

  if (!file) {
    return;
  }

  // Validate file size (2MB max)
  if (file.size > 2 * 1024 * 1024) {
    alert("File size must be less than 2MB");
    input.value = "";
    return;
  }

  // Validate file type
  if (fileType === "photo") {
    if (!file.type.match("image/jpeg")) {
      alert("Only JPG images are allowed");
      input.value = "";
      return;
    }
  } else if (fileType === "attachment") {
    if (file.type !== "application/pdf") {
      alert("Only PDF files are allowed");
      input.value = "";
      return;
    }
  }

  isUploadingFile = true;

  if (fileType === "photo") {
    document.getElementById("photoPreview").innerHTML = "⏳ Uploading...";
  } else if (fileType === "attachment") {
    document.getElementById("attachmentPreview").innerHTML = "⏳ Uploading...";
  }

  // Upload file
  const formData = new FormData();
  formData.append("file", file);
  formData.append("fileType", fileType);

  fetch("upload", {
    method: "POST",
    body: formData,
  })
    .then((response) => response.text())
    .then((data) => {
      isUploadingFile = false;

      if (data.startsWith("success:")) {
        const filePath = data.substring(8);

        if (fileType === "photo") {
          document.getElementById("photoPath").value = filePath;
          document.getElementById("photoPreview").innerHTML = "✅ Uploaded: " + file.name;
        } else if (fileType === "attachment") {
          document.getElementById("attachmentPath").value = filePath;
          document.getElementById("attachmentPreview").innerHTML = "✅ Uploaded: " + file.name;
        }

        alert("File uploaded successfully! You can now save the student.");
      } else {
        alert("Error uploading file: " + data.substring(6));
        input.value = "";

        if (fileType === "photo") {
          document.getElementById("photoPreview").innerHTML = "";
        } else if (fileType === "attachment") {
          document.getElementById("attachmentPreview").innerHTML = "";
        }
      }
    })
    .catch((error) => {
      console.error("Error uploading file:", error);
      isUploadingFile = false;
      alert("Error uploading file. Please try again.");
      input.value = "";

      if (fileType === "photo") {
        document.getElementById("photoPreview").innerHTML = "";
      } else if (fileType === "attachment") {
        document.getElementById("attachmentPreview").innerHTML = "";
      }
    });
}

// Load statistics
function loadStatistics() {
  fetch("students?action=statistics")
    .then(response => response.text())
    .then(data => {
      document.getElementById("statisticsContent").innerHTML = data;
      document.getElementById("statisticsContainer").style.display = "block";
    })
    .catch(error => {
      console.error("Error loading statistics:", error);
      alert("Error loading statistics. Please try again.");
    });
}

// Toggle statistics visibility
function toggleStatistics() {
  const container = document.getElementById("statisticsContainer");
  container.style.display = container.style.display === "none" ? "block" : "none";
}

// Close modal when clicking outside
window.onclick = (event) => {
  const modal = document.getElementById("studentModal");
  if (event.target === modal) {
    closeModal();
  }
};

// Global variables for sorting state
let currentSortColumn = null;
let currentSortOrder = "asc";
let studentsData = [];
let isUploadingFile = false;