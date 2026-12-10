const STORAGE_KEY = "careplus_hospital_state_v1";

function todayISO(offsetDays = 0) {
  const d = new Date();
  d.setDate(d.getDate() + offsetDays);
  return d.toISOString().slice(0, 10);
}

function nowTimestamp() {
  const d = new Date();
  return d.toISOString().slice(0, 16).replace("T", " ");
}

function createSeedState() {
  const wards = [
    { wardNumber: "W-101", wardName: "General Medical Ward", department: "Internal Medicine", capacity: 8, beds: [] },
    { wardNumber: "W-102", wardName: "Surgical & Ortho Ward", department: "General Surgery", capacity: 6, beds: [] },
    { wardNumber: "W-201", wardName: "Intensive Care Unit (ICU)", department: "Critical Care", capacity: 4, beds: [] },
    { wardNumber: "W-202", wardName: "Pediatrics Ward", department: "Pediatrics", capacity: 6, beds: [] }
  ];

  wards.forEach((w) => {
    for (let i = 1; i <= w.capacity; i++) {
      const code = `${w.wardNumber}-B${i < 10 ? "0" + i : i}`;
      w.beds.push({ bedNumber: code, wardNumber: w.wardNumber, occupied: false, currentAdmissionId: null });
    }
  });

  const doctors = [
    { doctorId: "DOC-101", name: "Dr. Ananya Sharma", specialization: "Cardiology & Critical Care", contactNumber: "9845011223" },
    { doctorId: "DOC-102", name: "Dr. Rajesh Nair", specialization: "General Medicine", contactNumber: "9845022334" },
    { doctorId: "DOC-103", name: "Dr. Vikram Patel", specialization: "Orthopedic Surgery", contactNumber: "9845033445" },
    { doctorId: "DOC-104", name: "Dr. Meera Krishnan", specialization: "Pediatrics", contactNumber: "9845044556" }
  ];

  const patients = [
    { patientId: "PAT-1001", name: "Aarav Kulkarni", age: 58, gender: "Male", contactNumber: "9880112233", address: "42 MG Road, Indiranagar, Bengaluru", emergencyContactName: "Sunita Kulkarni", emergencyContactNumber: "9880112244" },
    { patientId: "PAT-1002", name: "Priya Deshmukh", age: 34, gender: "Female", contactNumber: "9880223344", address: "18 Jayanagar 4th Block, Bengaluru", emergencyContactName: "Rohan Deshmukh", emergencyContactNumber: "9880223355" },
    { patientId: "PAT-1003", name: "Mohammed Irfan", age: 67, gender: "Male", contactNumber: "9880334455", address: "77 Frazer Town, Bengaluru", emergencyContactName: "Ayesha Begum", emergencyContactNumber: "9880334466" },
    { patientId: "PAT-1004", name: "Kavya Menon", age: 9, gender: "Female", contactNumber: "9880445566", address: "12 Koramangala 6th Block, Bengaluru", emergencyContactName: "Suresh Menon", emergencyContactNumber: "9880445577" },
    { patientId: "PAT-1005", name: "Sandeep Verma", age: 45, gender: "Male", contactNumber: "9880556677", address: "90 Whitefield Main Rd, Bengaluru", emergencyContactName: "Neha Verma", emergencyContactNumber: "9880556688" },
    { patientId: "PAT-1006", name: "Lakshmi Narayanan", age: 51, gender: "Female", contactNumber: "9880667788", address: "5 Malleshwaram 8th Cross, Bengaluru", emergencyContactName: "Karthik Narayanan", emergencyContactNumber: "9880667799" },
    { patientId: "PAT-1007", name: "Devansh Rao", age: 29, gender: "Male", contactNumber: "9880778899", address: "31 HSR Layout Sector 2, Bengaluru", emergencyContactName: "Anjali Rao", emergencyContactNumber: "9880778800" }
  ];

  const admissions = [
    {
      admissionId: "ADM-5001", patientId: "PAT-1001", wardNumber: "W-201", bedNumber: "W-201-B01", doctorId: "DOC-101",
      admissionDate: todayISO(-4), reason: "Acute coronary syndrome & chest pain", status: "Admitted", currentCondition: "Critical",
      dischargeDate: null, finalCondition: null, dischargeSummary: null,
      conditionHistory: [
        { recordId: "CND-1", timestamp: `${todayISO(-4)} 09:30`, condition: "Critical", recordedBy: "Dr. Ananya Sharma", notes: "Initial assessment on admission: Acute coronary syndrome & chest pain" },
        { recordId: "CND-2", timestamp: `${todayISO(-2)} 14:15`, condition: "Critical", recordedBy: "Dr. Ananya Sharma", notes: "Continuous ECG and troponin monitoring in ICU; on IV nitroglycerin." }
      ]
    },
    {
      admissionId: "ADM-5002", patientId: "PAT-1002", wardNumber: "W-102", bedNumber: "W-102-B01", doctorId: "DOC-103",
      admissionDate: todayISO(-5), reason: "Right tibia fracture post-road accident", status: "Admitted", currentCondition: "Recovering",
      dischargeDate: null, finalCondition: null, dischargeSummary: null,
      conditionHistory: [
        { recordId: "CND-3", timestamp: `${todayISO(-5)} 09:30`, condition: "Stable", recordedBy: "Dr. Vikram Patel", notes: "Initial assessment on admission" },
        { recordId: "CND-4", timestamp: `${todayISO(-1)} 10:45`, condition: "Recovering", recordedBy: "Dr. Vikram Patel", notes: "Post-operative ORIF recovery satisfactory; minimal swelling." }
      ]
    },
    {
      admissionId: "ADM-5003", patientId: "PAT-1003", wardNumber: "W-201", bedNumber: "W-201-B02", doctorId: "DOC-101",
      admissionDate: todayISO(-2), reason: "Severe respiratory distress & COPD exacerbation", status: "Admitted", currentCondition: "Critical",
      dischargeDate: null, finalCondition: null, dischargeSummary: null,
      conditionHistory: [
        { recordId: "CND-5", timestamp: `${todayISO(-2)} 09:30`, condition: "Critical", recordedBy: "Dr. Ananya Sharma", notes: "BiPAP support started in ICU." }
      ]
    },
    {
      admissionId: "ADM-5004", patientId: "PAT-1004", wardNumber: "W-202", bedNumber: "W-202-B01", doctorId: "DOC-104",
      admissionDate: todayISO(-3), reason: "High-grade dengue fever with dehydration", status: "Admitted", currentCondition: "Recovering",
      dischargeDate: null, finalCondition: null, dischargeSummary: null,
      conditionHistory: [
        { recordId: "CND-6", timestamp: `${todayISO(-3)} 09:30`, condition: "Stable", recordedBy: "Dr. Meera Krishnan", notes: "IV fluid resuscitation started." },
        { recordId: "CND-7", timestamp: `${todayISO(0)} 08:30`, condition: "Recovering", recordedBy: "Dr. Meera Krishnan", notes: "Platelet count rising from 68,000 to 112,000; afebrile for 18 hours." }
      ]
    },
    {
      admissionId: "ADM-5005", patientId: "PAT-1005", wardNumber: "W-101", bedNumber: "W-101-B01", doctorId: "DOC-102",
      admissionDate: todayISO(-3), reason: "Uncontrolled hyperglycemia and urinary tract infection", status: "Admitted", currentCondition: "Normal",
      dischargeDate: null, finalCondition: null, dischargeSummary: null,
      conditionHistory: [
        { recordId: "CND-8", timestamp: `${todayISO(-3)} 09:30`, condition: "Normal", recordedBy: "Dr. Rajesh Nair", notes: "Blood glucose monitoring initiated." }
      ]
    },
    {
      admissionId: "ADM-5006", patientId: "PAT-1006", wardNumber: "W-101", bedNumber: "W-101-B02", doctorId: "DOC-102",
      admissionDate: todayISO(-7), reason: "Community-acquired pneumonia", status: "Discharged", currentCondition: "Normal",
      dischargeDate: todayISO(-1), finalCondition: "Normal",
      dischargeSummary: "Afebrile for 48 hours, SpO2 98% on room air. Advised oral antibiotics for 5 days and follow-up in 1 week.",
      conditionHistory: [
        { recordId: "CND-9", timestamp: `${todayISO(-7)} 09:30`, condition: "Stable", recordedBy: "Dr. Rajesh Nair", notes: "Admitted for IV antibiotic therapy." },
        { recordId: "CND-10", timestamp: `${todayISO(-1)} 11:00`, condition: "Normal", recordedBy: "Dr. Rajesh Nair", notes: "Discharge evaluation completed." }
      ]
    }
  ];

  // Mark active beds occupied
  admissions.forEach((adm) => {
    if (adm.status === "Admitted") {
      const ward = wards.find((w) => w.wardNumber === adm.wardNumber);
      const bed = ward.beds.find((b) => b.bedNumber === adm.bedNumber);
      bed.occupied = true;
      bed.currentAdmissionId = adm.admissionId;
    }
  });

  const treatments = [
    { treatmentId: "TRT-1", admissionId: "ADM-5001", patientId: "PAT-1001", doctorId: "DOC-101", treatmentDate: todayISO(-4), diagnosis: "Acute Myocardial Ischemia", medicines: "Aspirin 150mg, Clopidogrel 75mg, IV Heparin, Oxygen 4L/min", remarks: "Strict bed rest; repeat echocardiogram scheduled." },
    { treatmentId: "TRT-2", admissionId: "ADM-5001", patientId: "PAT-1001", doctorId: "DOC-101", treatmentDate: todayISO(-1), diagnosis: "Stabilizing Cardiac Rhythm", medicines: "Atorvastatin 40mg OD, Metoprolol 25mg BD, Cardiac Monitoring", remarks: "Hemodynamics improving; remain in ICU 24 more hours." },
    { treatmentId: "TRT-3", admissionId: "ADM-5002", patientId: "PAT-1002", doctorId: "DOC-103", treatmentDate: todayISO(-4), diagnosis: "Closed Fracture Right Tibia", medicines: "Cefuroxime 1.5g IV BD, Paracetamol 650mg TDS, Limb Elevation", remarks: "Physiotherapy consultation initiated." },
    { treatmentId: "TRT-4", admissionId: "ADM-5003", patientId: "PAT-1003", doctorId: "DOC-101", treatmentDate: todayISO(-2), diagnosis: "Acute COPD Exacerbation", medicines: "BiPAP Support, Nebulized Salbutamol + Ipratropium q4h, Hydrocortisone 100mg IV", remarks: "Close ABG monitoring every 6 hours." },
    { treatmentId: "TRT-5", admissionId: "ADM-5004", patientId: "PAT-1004", doctorId: "DOC-104", treatmentDate: todayISO(-2), diagnosis: "Dengue Fever without Warning Signs", medicines: "IV Ringer Lactate maintenance, Oral Hydration, Paracetamol PRN", remarks: "Continue daily CBC monitoring." },
    { treatmentId: "TRT-6", admissionId: "ADM-5005", patientId: "PAT-1005", doctorId: "DOC-102", treatmentDate: todayISO(-2), diagnosis: "Type 2 Diabetes Mellitus with UTI", medicines: "Inj. Insulin Actrapid sliding scale, Ceftriaxone 1g IV BD", remarks: "Fasting blood sugar trending down to 132 mg/dL." },
    { treatmentId: "TRT-7", admissionId: "ADM-5006", patientId: "PAT-1006", doctorId: "DOC-102", treatmentDate: todayISO(-6), diagnosis: "Right Lower Lobe Pneumonia", medicines: "Amoxicillin-Clavulanate 1.2g IV BD, Azithromycin 500mg OD", remarks: "Good response to antibiotic therapy." }
  ];

  return {
    wards,
    doctors,
    patients,
    admissions,
    treatments,
    seq: { patient: 1008, doctor: 105, admission: 5007, condition: 11, treatment: 8 }
  };
}

let state = loadState();
let selectedWardNumber = state.wards[0]?.wardNumber || null;
let selectedDoctorId = state.doctors[0]?.doctorId || null;

function loadState() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) return JSON.parse(raw);
  } catch (e) {
    // ignore storage errors
  }
  return createSeedState();
}

function saveState() {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  } catch (e) {
    // ignore storage errors
  }
}

const VIEW_META = {
  dashboard: ["Hospital Executive Dashboard", "Real-time inpatient admissions, bed availability, critical alerts, and doctor workload."],
  patients: ["Patient Registration", "Register new patients with auto-generated unique IDs, demographics, and emergency contacts."],
  admissions: ["Patient Admission Management", "Admit registered patients to available ward beds and assign responsible doctors."],
  wards: ["Ward & Bed Management", "Monitor ward capacity, occupied vs available beds, and inspect individual bed allocation."],
  doctors: ["Doctor Management", "Add doctors, assign or reassign doctors to admitted patients, and view doctor rosters."],
  conditions: ["Patient Condition Monitoring", "Update inpatient clinical conditions (Normal, Stable, Critical, Recovering) with audit history."],
  treatments: ["Treatment History & Clinical Notes", "Record diagnoses, prescribed medicines, treatment dates, and doctor remarks."],
  discharge: ["Patient Discharge Management", "Finalize patient discharges, record discharge summaries, and release occupied beds."]
};

function showToast(msg, isError = false) {
  const el = document.getElementById("toastBanner");
  el.textContent = msg;
  el.className = `toast ${isError ? "toast-err" : "toast-ok"}`;
  clearTimeout(showToast._timer);
  showToast._timer = setTimeout(() => el.classList.add("hidden"), 4500);
}

function conditionBadge(cond) {
  if (!cond) return "-";
  return `<span class="badge badge-${cond.toLowerCase()}">${escapeHtml(cond)}</span>`;
}

function statusBadge(status) {
  return `<span class="badge badge-${status.toLowerCase()}">${escapeHtml(status)}</span>`;
}

function escapeHtml(str) {
  return String(str ?? "")
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;");
}

function getPatient(id) {
  return state.patients.find((p) => p.patientId === id);
}

function getDoctor(id) {
  return state.doctors.find((d) => d.doctorId === id);
}

function getWard(no) {
  return state.wards.find((w) => w.wardNumber === no);
}

function isPatientAdmitted(patientId) {
  return state.admissions.some((a) => a.patientId === patientId && a.status === "Admitted");
}

function activeAdmissions() {
  return state.admissions.filter((a) => a.status === "Admitted");
}

function dischargedAdmissions() {
  return state.admissions.filter((a) => a.status === "Discharged");
}

function validatePhone(phone, label) {
  const digits = String(phone || "").replace(/\D/g, "");
  if (digits.length < 7 || digits.length > 15) {
    throw new Error(`${label} must contain 7 to 15 digits.`);
  }
}

/* Navigation */
document.querySelectorAll(".nav-btn").forEach((btn) => {
  btn.addEventListener("click", () => {
    const view = btn.dataset.view;
    document.querySelectorAll(".nav-btn").forEach((b) => b.classList.remove("active"));
    btn.classList.add("active");
    document.querySelectorAll(".view").forEach((v) => v.classList.remove("active"));
    document.getElementById(`view-${view}`).classList.add("active");
    const [title, subtitle] = VIEW_META[view];
    document.getElementById("headerTitle").textContent = title;
    document.getElementById("headerSubtitle").textContent = subtitle;
    renderAll();
  });
});

document.getElementById("resetDemoBtn").addEventListener("click", () => {
  state = createSeedState();
  selectedWardNumber = state.wards[0].wardNumber;
  selectedDoctorId = state.doctors[0].doctorId;
  saveState();
  renderAll();
  showToast("Sample hospital records restored.");
});

/* Render Everything */
function renderAll() {
  document.getElementById("todayBadge").textContent = `Date: ${todayISO()}`;
  renderDashboard();
  renderPatients();
  renderAdmissions();
  renderWards();
  renderDoctors();
  renderConditions();
  renderTreatments();
  renderDischarge();
  renderFooter();
}

function renderFooter() {
  const totalCap = state.wards.reduce((s, w) => s + w.beds.length, 0);
  const occ = state.wards.reduce((s, w) => s + w.beds.filter((b) => b.occupied).length, 0);
  const crit = activeAdmissions().filter((a) => a.currentCondition === "Critical").length;
  document.getElementById("statusFooter").textContent =
    `Registered: ${state.patients.length}  |  Currently Admitted: ${activeAdmissions().length}  |  Discharged: ${dischargedAdmissions().length}  |  Beds Available: ${totalCap - occ}/${totalCap}  |  Critical Patients: ${crit}`;
}

function renderDashboard() {
  const totalCap = state.wards.reduce((s, w) => s + w.beds.length, 0);
  const occ = state.wards.reduce((s, w) => s + w.beds.filter((b) => b.occupied).length, 0);
  const avail = totalCap - occ;
  const criticalList = activeAdmissions().filter((a) => a.currentCondition === "Critical");
  const pct = totalCap === 0 ? 0 : Math.round((occ * 100) / totalCap);

  const kpis = [
    ["Registered Patients", state.patients.length, "Total patient profiles", "#1d4ed8"],
    ["Currently Admitted", activeAdmissions().length, "Active inpatients", "#0d7377"],
    ["Discharged Patients", dischargedAdmissions().length, "Completed admissions", "#15803d"],
    ["Critical Patients", criticalList.length, "Immediate monitoring", "#dc2626"],
    ["Hospital Wards", state.wards.length, "Operational wards", "#0284c7"],
    ["Occupied Beds", occ, "Currently in use", "#d97706"],
    ["Available Beds", avail, "Ready for admission", "#15803d"],
    ["Bed Occupancy Rate", `${pct}%`, "Occupied / Total beds", "#475569"]
  ];

  document.getElementById("kpiGrid").innerHTML = kpis
    .map(([t, v, c, color]) => `
      <div class="kpi-card" style="border-top-color:${color}">
        <div class="kpi-title">${t}</div>
        <div class="kpi-value">${v}</div>
        <div class="kpi-caption" style="color:${color}">${c}</div>
      </div>`)
    .join("");

  const banner = document.getElementById("criticalBanner");
  if (criticalList.length > 0) {
    banner.classList.remove("hidden");
    const names = criticalList.map((a) => `${getPatient(a.patientId).name} (${a.wardNumber}/${a.bedNumber})`).join(", ");
    document.getElementById("criticalBannerText").textContent = `${criticalList.length} critical inpatient(s) require immediate attention: ${names}`;
  } else {
    banner.classList.add("hidden");
  }

  const q = document.getElementById("dashSearch").value.trim().toLowerCase();
  const cf = document.getElementById("dashConditionFilter").value;
  const rows = activeAdmissions().filter((a) => {
    const p = getPatient(a.patientId);
    const d = getDoctor(a.doctorId);
    const matchQ = !q || [a.admissionId, a.patientId, p.name, a.wardNumber, d.name].some((x) => x.toLowerCase().includes(q));
    const matchC = cf === "ALL" || a.currentCondition === cf;
    return matchQ && matchC;
  });

  document.getElementById("dashInpatientsBody").innerHTML = rows.length
    ? rows.map((a) => {
        const p = getPatient(a.patientId);
        const d = getDoctor(a.doctorId);
        return `<tr>
          <td>${a.admissionId}</td>
          <td>${escapeHtml(p.name)} (${p.patientId})</td>
          <td>${a.wardNumber} (${a.bedNumber})</td>
          <td>${escapeHtml(d.name)}</td>
          <td>${a.admissionDate}</td>
          <td>${conditionBadge(a.currentCondition)}</td>
          <td>${statusBadge(a.status)}</td>
        </tr>`;
      }).join("")
    : `<tr><td colspan="7">No matching admitted patients found.</td></tr>`;

  document.getElementById("dashDoctorCountBody").innerHTML = state.doctors.map((d) => {
    const act = state.admissions.filter((a) => a.doctorId === d.doctorId && a.status === "Admitted").length;
    const dis = state.admissions.filter((a) => a.doctorId === d.doctorId && a.status === "Discharged").length;
    return `<tr><td>${d.doctorId}</td><td>${escapeHtml(d.name)}</td><td>${escapeHtml(d.specialization)}</td><td>${act}</td><td>${dis}</td><td>${act + dis}</td></tr>`;
  }).join("");

  document.getElementById("dashWardBody").innerHTML = state.wards.map((w) => {
    const occCount = w.beds.filter((b) => b.occupied).length;
    return `<tr><td>${w.wardNumber}</td><td>${escapeHtml(w.wardName)}</td><td>${w.beds.length}</td><td>${occCount}</td><td>${w.beds.length - occCount}</td></tr>`;
  }).join("");
}

["dashSearch", "dashConditionFilter"].forEach((id) => document.getElementById(id).addEventListener("input", renderDashboard));

/* Module 1: Patients */
function renderPatients() {
  document.getElementById("patIdPreview").value = `PAT-${state.seq.patient}`;
  const q = document.getElementById("patSearch").value.trim().toLowerCase();
  const gf = document.getElementById("patGenderFilter").value;
  const rows = state.patients.filter((p) => {
    const matchQ = !q || [p.patientId, p.name, p.contactNumber, p.emergencyContactName].some((x) => x.toLowerCase().includes(q));
    const matchG = gf === "ALL" || p.gender === gf;
    return matchQ && matchG;
  });

  document.getElementById("patientTableBody").innerHTML = rows.map((p) => `<tr>
    <td>${p.patientId}</td>
    <td>${escapeHtml(p.name)}</td>
    <td>${p.age}</td>
    <td>${p.gender}</td>
    <td>${escapeHtml(p.contactNumber)}</td>
    <td>${escapeHtml(p.address)}</td>
    <td>${escapeHtml(p.emergencyContactName)} (${escapeHtml(p.emergencyContactNumber)})</td>
    <td>${isPatientAdmitted(p.patientId) ? statusBadge("Admitted") : "Not Admitted"}</td>
  </tr>`).join("");
}

["patSearch", "patGenderFilter"].forEach((id) => document.getElementById(id).addEventListener("input", renderPatients));

document.getElementById("patientForm").addEventListener("submit", (e) => {
  e.preventDefault();
  try {
    const name = document.getElementById("patName").value.trim();
    const age = Number(document.getElementById("patAge").value);
    const gender = document.getElementById("patGender").value;
    const phone = document.getElementById("patPhone").value.trim();
    const emgName = document.getElementById("patEmgName").value.trim();
    const emgPhone = document.getElementById("patEmgPhone").value.trim();
    const address = document.getElementById("patAddress").value.trim();

    if (!name || !address || !emgName) throw new Error("All required fields must be filled.");
    if (Number.isNaN(age) || age < 0 || age > 130) throw new Error("Age must be between 0 and 130.");
    validatePhone(phone, "Contact number");
    validatePhone(emgPhone, "Emergency contact number");

    const patientId = `PAT-${state.seq.patient++}`;
    state.patients.push({ patientId, name, age, gender, contactNumber: phone, address, emergencyContactName: emgName, emergencyContactNumber: emgPhone });
    e.target.reset();
    saveState();
    renderAll();
    showToast(`Patient ${name} registered with ID ${patientId}.`);
  } catch (err) {
    showToast(err.message, true);
  }
});

/* Module 2: Admissions */
function populateBedsForWard() {
  const wardNo = document.getElementById("admWardSelect").value;
  const ward = getWard(wardNo);
  const bedSelect = document.getElementById("admBedSelect");
  const hint = document.getElementById("admBedHint");
  if (!ward) {
    bedSelect.innerHTML = "";
    hint.textContent = "";
    return;
  }
  const freeBeds = ward.beds.filter((b) => !b.occupied);
  bedSelect.innerHTML = freeBeds.map((b) => `<option value="${b.bedNumber}">${b.bedNumber} [Available]</option>`).join("");
  hint.textContent = freeBeds.length
    ? `${freeBeds.length} of ${ward.beds.length} beds free (occupied beds are blocked).`
    : `Ward ${ward.wardNumber} is full!`;
}

document.getElementById("admWardSelect").addEventListener("change", populateBedsForWard);

function renderAdmissions() {
  document.getElementById("admIdPreview").value = `ADM-${state.seq.admission}`;
  if (!document.getElementById("admDate").value) {
    document.getElementById("admDate").value = todayISO();
  }

  const eligible = state.patients.filter((p) => !isPatientAdmitted(p.patientId));
  document.getElementById("admPatientSelect").innerHTML = eligible.length
    ? eligible.map((p) => `<option value="${p.patientId}">${p.patientId} - ${escapeHtml(p.name)}</option>`).join("")
    : `<option value="">No eligible non-admitted patients</option>`;

  const prevWard = document.getElementById("admWardSelect").value;
  document.getElementById("admWardSelect").innerHTML = state.wards.map((w) => {
    const free = w.beds.filter((b) => !b.occupied).length;
    return `<option value="${w.wardNumber}">${w.wardNumber} - ${escapeHtml(w.wardName)} (${free}/${w.beds.length} free)</option>`;
  }).join("");
  if (prevWard && getWard(prevWard)) document.getElementById("admWardSelect").value = prevWard;
  populateBedsForWard();

  document.getElementById("admDoctorSelect").innerHTML = state.doctors
    .map((d) => `<option value="${d.doctorId}">${d.doctorId} - ${escapeHtml(d.name)} (${escapeHtml(d.specialization)})</option>`)
    .join("");

  const q = document.getElementById("admSearch").value.trim().toLowerCase();
  const sf = document.getElementById("admStatusFilter").value;
  const rows = state.admissions.filter((a) => {
    const p = getPatient(a.patientId);
    const d = getDoctor(a.doctorId);
    const matchQ = !q || [a.admissionId, a.patientId, p.name, a.wardNumber, a.bedNumber, d.name].some((x) => x.toLowerCase().includes(q));
    const matchS = sf === "ALL" || a.status === sf;
    return matchQ && matchS;
  });

  document.getElementById("admissionTableBody").innerHTML = rows.map((a) => {
    const p = getPatient(a.patientId);
    const d = getDoctor(a.doctorId);
    return `<tr>
      <td>${a.admissionId}</td>
      <td>${escapeHtml(p.name)} (${p.patientId})</td>
      <td>${a.wardNumber} / ${a.bedNumber}</td>
      <td>${escapeHtml(d.name)}</td>
      <td>${a.admissionDate}</td>
      <td>${escapeHtml(a.reason)}</td>
      <td>${conditionBadge(a.currentCondition)}</td>
      <td>${statusBadge(a.status)}</td>
    </tr>`;
  }).join("");
}

["admSearch", "admStatusFilter"].forEach((id) => document.getElementById(id).addEventListener("input", renderAdmissions));

document.getElementById("admissionForm").addEventListener("submit", (e) => {
  e.preventDefault();
  try {
    const patientId = document.getElementById("admPatientSelect").value;
    const wardNumber = document.getElementById("admWardSelect").value;
    const bedNumber = document.getElementById("admBedSelect").value;
    const doctorId = document.getElementById("admDoctorSelect").value;
    const admissionDate = document.getElementById("admDate").value;
    const currentCondition = document.getElementById("admConditionSelect").value;
    const reason = document.getElementById("admReason").value.trim();

    if (!patientId) throw new Error("No eligible registered patient selected.");
    if (isPatientAdmitted(patientId)) throw new Error("Selected patient is already admitted.");
    const ward = getWard(wardNumber);
    const bed = ward?.beds.find((b) => b.bedNumber === bedNumber);
    if (!bed) throw new Error("Please select an available bed.");
    if (bed.occupied) throw new Error(`Bed ${bed.bedNumber} is already occupied!`);
    if (!reason) throw new Error("Reason for admission is required.");

    const admissionId = `ADM-${state.seq.admission++}`;
    bed.occupied = true;
    bed.currentAdmissionId = admissionId;
    state.admissions.push({
      admissionId, patientId, wardNumber, bedNumber, doctorId, admissionDate, reason,
      status: "Admitted", currentCondition, dischargeDate: null, finalCondition: null, dischargeSummary: null,
      conditionHistory: [{
        recordId: `CND-${state.seq.condition++}`,
        timestamp: `${admissionDate} 09:30`,
        condition: currentCondition,
        recordedBy: getDoctor(doctorId).name,
        notes: `Initial assessment on admission: ${reason}`
      }]
    });

    document.getElementById("admReason").value = "";
    saveState();
    renderAll();
    showToast(`Admitted ${getPatient(patientId).name} (${admissionId}) to ${wardNumber} / ${bedNumber}.`);
  } catch (err) {
    showToast(err.message, true);
  }
});

/* Module 3: Wards */
function renderWards() {
  document.getElementById("wardTableBody").innerHTML = state.wards.map((w) => {
    const occ = w.beds.filter((b) => b.occupied).length;
    const avail = w.beds.length - occ;
    const cls = w.wardNumber === selectedWardNumber ? "clickable selected-row" : "clickable";
    return `<tr class="${cls}" data-ward="${w.wardNumber}">
      <td>${w.wardNumber}</td>
      <td>${escapeHtml(w.wardName)}</td>
      <td>${escapeHtml(w.department)}</td>
      <td>${w.beds.length}</td>
      <td>${occ}</td>
      <td>${avail}</td>
      <td>${avail === 0 ? "FULL" : `${avail} Beds Open`}</td>
    </tr>`;
  }).join("");

  document.querySelectorAll("#wardTableBody tr").forEach((tr) => {
    tr.addEventListener("click", () => {
      selectedWardNumber = tr.dataset.ward;
      renderWards();
    });
  });

  const ward = getWard(selectedWardNumber) || state.wards[0];
  if (ward) {
    const occ = ward.beds.filter((b) => b.occupied).length;
    document.getElementById("bedMapTitle").textContent =
      `Bed Allocation Map: ${ward.wardNumber} - ${ward.wardName} (${occ} occupied, ${ward.beds.length - occ} available)`;

    document.getElementById("bedMatrix").innerHTML = ward.beds.map((b) => {
      if (b.occupied) {
        const adm = state.admissions.find((a) => a.admissionId === b.currentAdmissionId);
        const pat = adm ? getPatient(adm.patientId) : null;
        return `<div class="bed-card occupied">
          <div class="bed-code">${b.bedNumber}</div>
          <span class="bed-state">OCCUPIED</span>
          <div class="bed-info">${pat ? `${escapeHtml(pat.name)} (${pat.patientId} | ${adm.currentCondition})` : b.currentAdmissionId}</div>
        </div>`;
      }
      return `<div class="bed-card available">
        <div class="bed-code">${b.bedNumber}</div>
        <span class="bed-state">AVAILABLE</span>
        <div class="bed-info">Ready for patient assignment</div>
      </div>`;
    }).join("");
  }
}

document.getElementById("wardForm").addEventListener("submit", (e) => {
  e.preventDefault();
  try {
    const wardNumber = document.getElementById("wardNo").value.trim().toUpperCase();
    const wardName = document.getElementById("wardName").value.trim();
    const department = document.getElementById("wardDept").value.trim();
    const capacity = Number(document.getElementById("wardCap").value);
    if (!wardNumber || !wardName || !department) throw new Error("All ward fields are required.");
    if (getWard(wardNumber)) throw new Error(`Ward ${wardNumber} already exists.`);
    if (Number.isNaN(capacity) || capacity < 1 || capacity > 50) throw new Error("Capacity must be between 1 and 50.");

    const beds = [];
    for (let i = 1; i <= capacity; i++) {
      beds.push({ bedNumber: `${wardNumber}-B${i < 10 ? "0" + i : i}`, wardNumber, occupied: false, currentAdmissionId: null });
    }
    state.wards.push({ wardNumber, wardName, department, capacity, beds });
    selectedWardNumber = wardNumber;
    e.target.reset();
    saveState();
    renderAll();
    showToast(`Ward ${wardNumber} (${capacity} beds) created.`);
  } catch (err) {
    showToast(err.message, true);
  }
});

/* Module 4: Doctors */
function renderDoctors() {
  document.getElementById("docIdInput").placeholder = `Auto (DOC-${state.seq.doctor}) or custom`;
  document.getElementById("reassignAdmSelect").innerHTML = activeAdmissions()
    .map((a) => `<option value="${a.admissionId}">${a.admissionId} | ${escapeHtml(getPatient(a.patientId).name)} (${a.wardNumber}/${a.bedNumber})</option>`)
    .join("");
  document.getElementById("reassignDocSelect").innerHTML = state.doctors
    .map((d) => `<option value="${d.doctorId}">${d.doctorId} - ${escapeHtml(d.name)} (${escapeHtml(d.specialization)})</option>`)
    .join("");

  const q = document.getElementById("docSearch").value.trim().toLowerCase();
  const docs = state.doctors.filter((d) => !q || [d.doctorId, d.name, d.specialization].some((x) => x.toLowerCase().includes(q)));

  document.getElementById("doctorTableBody").innerHTML = docs.map((d) => {
    const activeCount = state.admissions.filter((a) => a.doctorId === d.doctorId && a.status === "Admitted").length;
    const cls = d.doctorId === selectedDoctorId ? "clickable selected-row" : "clickable";
    return `<tr class="${cls}" data-doc="${d.doctorId}">
      <td>${d.doctorId}</td>
      <td>${escapeHtml(d.name)}</td>
      <td>${escapeHtml(d.specialization)}</td>
      <td>${escapeHtml(d.contactNumber)}</td>
      <td>${activeCount}</td>
    </tr>`;
  }).join("");

  document.querySelectorAll("#doctorTableBody tr").forEach((tr) => {
    tr.addEventListener("click", () => {
      selectedDoctorId = tr.dataset.doc;
      renderDoctors();
    });
  });

  const selDoc = getDoctor(selectedDoctorId) || state.doctors[0];
  if (selDoc) {
    const list = state.admissions.filter((a) => a.doctorId === selDoc.doctorId);
    document.getElementById("selectedDoctorTitle").textContent = `Patients Under ${selDoc.name} (${selDoc.specialization})`;
    document.getElementById("doctorPatientsBody").innerHTML = list.length
      ? list.map((a) => `<tr>
          <td>${a.admissionId}</td>
          <td>${escapeHtml(getPatient(a.patientId).name)} (${a.patientId})</td>
          <td>${a.wardNumber} / ${a.bedNumber}</td>
          <td>${a.admissionDate}</td>
          <td>${conditionBadge(a.currentCondition)}</td>
          <td>${statusBadge(a.status)}</td>
        </tr>`).join("")
      : `<tr><td colspan="6">No patients currently assigned to this doctor.</td></tr>`;
  }
}

document.getElementById("docSearch").addEventListener("input", renderDoctors);

document.getElementById("doctorForm").addEventListener("submit", (e) => {
  e.preventDefault();
  try {
    const customId = document.getElementById("docIdInput").value.trim().toUpperCase();
    const name = document.getElementById("docNameInput").value.trim();
    const specialization = document.getElementById("docSpecInput").value.trim();
    const contactNumber = document.getElementById("docPhoneInput").value.trim();
    if (!name || !specialization) throw new Error("Doctor name and specialization are required.");
    validatePhone(contactNumber, "Doctor contact number");

    const doctorId = customId || `DOC-${state.seq.doctor++}`;
    if (getDoctor(doctorId)) throw new Error(`Doctor ID ${doctorId} already exists.`);
    state.doctors.push({ doctorId, name, specialization, contactNumber });
    selectedDoctorId = doctorId;
    e.target.reset();
    saveState();
    renderAll();
    showToast(`${name} (${doctorId}) added to hospital roster.`);
  } catch (err) {
    showToast(err.message, true);
  }
});

document.getElementById("reassignForm").addEventListener("submit", (e) => {
  e.preventDefault();
  const admId = document.getElementById("reassignAdmSelect").value;
  const docId = document.getElementById("reassignDocSelect").value;
  const adm = state.admissions.find((a) => a.admissionId === admId);
  if (!adm) return showToast("Please select an admitted patient.", true);
  adm.doctorId = docId;
  selectedDoctorId = docId;
  saveState();
  renderAll();
  showToast(`${getDoctor(docId).name} assigned to ${getPatient(adm.patientId).name}.`);
});

/* Module 5: Condition Monitoring */
function renderConditions() {
  const active = activeAdmissions();
  const sel = document.getElementById("condAdmSelect");
  const prev = sel.value;
  sel.innerHTML = active.map((a) => `<option value="${a.admissionId}">${a.admissionId} | ${escapeHtml(getPatient(a.patientId).name)} (${a.wardNumber}/${a.bedNumber})</option>`).join("");
  if (prev && active.some((a) => a.admissionId === prev)) sel.value = prev;

  const chosen = active.find((a) => a.admissionId === sel.value) || active[0];
  document.getElementById("condActiveBody").innerHTML = active.map((a) => {
    const cls = chosen && a.admissionId === chosen.admissionId ? "clickable selected-row" : "clickable";
    return `<tr class="${cls}" data-adm="${a.admissionId}">
      <td>${escapeHtml(getPatient(a.patientId).name)} (${a.patientId})</td>
      <td>${a.wardNumber}/${a.bedNumber}</td>
      <td>${conditionBadge(a.currentCondition)}</td>
    </tr>`;
  }).join("");

  document.querySelectorAll("#condActiveBody tr").forEach((tr) => {
    tr.addEventListener("click", () => {
      document.getElementById("condAdmSelect").value = tr.dataset.adm;
      renderConditions();
    });
  });

  if (chosen) {
    document.getElementById("condCurrentBadgeWrap").innerHTML = `Current: ${conditionBadge(chosen.currentCondition)}`;
    document.getElementById("condHistoryTitle").textContent = `Condition History: ${getPatient(chosen.patientId).name} (${chosen.admissionId})`;
    document.getElementById("condHistoryBody").innerHTML = [...chosen.conditionHistory].reverse().map((r) => `<tr>
      <td>${r.timestamp}</td>
      <td>${conditionBadge(r.condition)}</td>
      <td>${escapeHtml(r.recordedBy)}</td>
      <td>${escapeHtml(r.notes)}</td>
    </tr>`).join("");
  } else {
    document.getElementById("condCurrentBadgeWrap").innerHTML = "";
    document.getElementById("condHistoryBody").innerHTML = "";
  }
}

document.getElementById("condAdmSelect").addEventListener("change", renderConditions);

document.getElementById("conditionForm").addEventListener("submit", (e) => {
  e.preventDefault();
  const admId = document.getElementById("condAdmSelect").value;
  const adm = activeAdmissions().find((a) => a.admissionId === admId);
  if (!adm) return showToast("Please select an admitted patient.", true);

  const cond = document.getElementById("condNewSelect").value;
  const by = document.getElementById("condRecordedBy").value.trim() || getDoctor(adm.doctorId).name;
  const notes = document.getElementById("condNotes").value.trim() || `Routine observation updated to ${cond}.`;

  adm.currentCondition = cond;
  adm.conditionHistory.push({ recordId: `CND-${state.seq.condition++}`, timestamp: nowTimestamp(), condition: cond, recordedBy: by, notes });
  document.getElementById("condNotes").value = "";
  saveState();
  renderAll();
  showToast(`${getPatient(adm.patientId).name}'s condition updated to ${cond}.`);
});

/* Module 6: Treatment History */
function renderTreatments() {
  if (!document.getElementById("trtDate").value) document.getElementById("trtDate").value = todayISO();
  const active = activeAdmissions();
  const admSel = document.getElementById("trtAdmSelect");
  const prevAdm = admSel.value;
  admSel.innerHTML = active.map((a) => `<option value="${a.admissionId}">${a.admissionId} | ${escapeHtml(getPatient(a.patientId).name)}</option>`).join("");
  if (prevAdm && active.some((a) => a.admissionId === prevAdm)) admSel.value = prevAdm;

  document.getElementById("trtDocSelect").innerHTML = state.doctors
    .map((d) => `<option value="${d.doctorId}">${escapeHtml(d.name)} (${escapeHtml(d.specialization)})</option>`)
    .join("");

  const filterSel = document.getElementById("trtPatientFilter");
  const prevFilter = filterSel.value || "ALL";
  filterSel.innerHTML = `<option value="ALL">All Patients</option>` +
    state.admissions.map((a) => `<option value="${a.admissionId}">${a.admissionId} - ${escapeHtml(getPatient(a.patientId).name)}</option>`).join("");
  filterSel.value = [...filterSel.options].some((o) => o.value === prevFilter) ? prevFilter : "ALL";

  const q = document.getElementById("trtSearch").value.trim().toLowerCase();
  const pf = filterSel.value;
  const rows = [...state.treatments].reverse().filter((t) => {
    const pat = getPatient(t.patientId);
    const doc = getDoctor(t.doctorId);
    const matchQ = !q || [t.treatmentId, pat.name, t.patientId, doc.name, t.diagnosis, t.medicines].some((x) => x.toLowerCase().includes(q));
    const matchP = pf === "ALL" || t.admissionId === pf;
    return matchQ && matchP;
  });

  document.getElementById("treatmentTableBody").innerHTML = rows.map((t) => `<tr>
    <td>${t.treatmentId}</td>
    <td>${t.treatmentDate}</td>
    <td>${escapeHtml(getPatient(t.patientId).name)} (${t.patientId})</td>
    <td>${escapeHtml(getDoctor(t.doctorId).name)}</td>
    <td>${escapeHtml(t.diagnosis)}</td>
    <td>${escapeHtml(t.medicines)}</td>
    <td>${escapeHtml(t.remarks)}</td>
  </tr>`).join("");
}

["trtSearch", "trtPatientFilter"].forEach((id) => document.getElementById(id).addEventListener("input", renderTreatments));

document.getElementById("treatmentForm").addEventListener("submit", (e) => {
  e.preventDefault();
  try {
    const admId = document.getElementById("trtAdmSelect").value;
    const adm = state.admissions.find((a) => a.admissionId === admId);
    if (!adm) throw new Error("Please select an inpatient admission.");
    const doctorId = document.getElementById("trtDocSelect").value;
    const treatmentDate = document.getElementById("trtDate").value;
    if (treatmentDate < adm.admissionDate) {
      throw new Error(`Treatment date cannot be earlier than admission date (${adm.admissionDate}).`);
    }
    const diagnosis = document.getElementById("trtDiagnosis").value.trim();
    const medicines = document.getElementById("trtMedicines").value.trim();
    const remarks = document.getElementById("trtRemarks").value.trim() || "No additional remarks.";
    if (!diagnosis || !medicines) throw new Error("Diagnosis and medicines/treatment are required.");

    const treatmentId = `TRT-${state.seq.treatment++}`;
    state.treatments.push({ treatmentId, admissionId: adm.admissionId, patientId: adm.patientId, doctorId, treatmentDate, diagnosis, medicines, remarks });
    document.getElementById("trtDiagnosis").value = "";
    document.getElementById("trtMedicines").value = "";
    document.getElementById("trtRemarks").value = "";
    saveState();
    renderAll();
    showToast(`Treatment ${treatmentId} recorded for ${getPatient(adm.patientId).name}.`);
  } catch (err) {
    showToast(err.message, true);
  }
});

/* Module 7: Discharge Management */
function renderDischarge() {
  if (!document.getElementById("disDate").value) document.getElementById("disDate").value = todayISO();
  const active = activeAdmissions();
  const sel = document.getElementById("disAdmSelect");
  const prev = sel.value;
  sel.innerHTML = active.length
    ? active.map((a) => `<option value="${a.admissionId}">${a.admissionId} | ${escapeHtml(getPatient(a.patientId).name)} (${a.wardNumber}/${a.bedNumber})</option>`).join("")
    : `<option value="">No active admitted patients</option>`;
  if (prev && active.some((a) => a.admissionId === prev)) sel.value = prev;

  const adm = active.find((a) => a.admissionId === sel.value);
  const info = document.getElementById("disSummaryInfo");
  if (adm) {
    info.textContent = `Ward: ${adm.wardNumber} (${getWard(adm.wardNumber).wardName})  |  Bed to Release: ${adm.bedNumber}  |  Doctor: ${getDoctor(adm.doctorId).name}  |  Admitted On: ${adm.admissionDate}  |  Current Condition: ${adm.currentCondition}`;
  } else {
    info.textContent = "No currently admitted patient selected.";
  }

  const q = document.getElementById("disSearch").value.trim().toLowerCase();
  const rows = dischargedAdmissions().filter((a) => {
    const p = getPatient(a.patientId);
    return !q || [a.admissionId, a.patientId, p.name, a.wardNumber, a.dischargeSummary || ""].some((x) => x.toLowerCase().includes(q));
  });

  document.getElementById("dischargedTableBody").innerHTML = rows.map((a) => `<tr>
    <td>${a.admissionId}</td>
    <td>${escapeHtml(getPatient(a.patientId).name)} (${a.patientId})</td>
    <td>${a.wardNumber} / ${a.bedNumber}</td>
    <td>${a.admissionDate}</td>
    <td>${a.dischargeDate}</td>
    <td>${conditionBadge(a.finalCondition)}</td>
    <td>${statusBadge(a.status)}</td>
    <td>${escapeHtml(a.dischargeSummary)}</td>
  </tr>`).join("");
}

document.getElementById("disAdmSelect").addEventListener("change", renderDischarge);
document.getElementById("disSearch").addEventListener("input", renderDischarge);

document.getElementById("dischargeForm").addEventListener("submit", (e) => {
  e.preventDefault();
  try {
    const admId = document.getElementById("disAdmSelect").value;
    const adm = activeAdmissions().find((a) => a.admissionId === admId);
    if (!adm) throw new Error("Please select a currently admitted patient.");
    const dischargeDate = document.getElementById("disDate").value;
    if (dischargeDate < adm.admissionDate) {
      throw new Error(`Discharge date cannot be before admission date (${adm.admissionDate}).`);
    }
    const finalCondition = document.getElementById("disCondition").value;
    const summary = document.getElementById("disSummary").value.trim();
    if (!summary) throw new Error("Discharge summary is required.");

    adm.status = "Discharged";
    adm.dischargeDate = dischargeDate;
    adm.finalCondition = finalCondition;
    adm.currentCondition = finalCondition;
    adm.dischargeSummary = summary;
    adm.conditionHistory.push({
      recordId: `CND-${state.seq.condition++}`,
      timestamp: `${dischargeDate} 11:00`,
      condition: finalCondition,
      recordedBy: getDoctor(adm.doctorId).name,
      notes: `Discharge evaluation: ${summary}`
    });

    const ward = getWard(adm.wardNumber);
    const bed = ward.beds.find((b) => b.bedNumber === adm.bedNumber);
    bed.occupied = false;
    bed.currentAdmissionId = null;

    document.getElementById("disSummary").value = "";
    saveState();
    renderAll();
    showToast(`${getPatient(adm.patientId).name} discharged. Bed ${adm.wardNumber}/${adm.bedNumber} is now available.`);
  } catch (err) {
    showToast(err.message, true);
  }
});

renderAll();
