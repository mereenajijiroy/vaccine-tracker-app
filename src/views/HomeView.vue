<template>
  <div class="app-container">
    <header>
      <h1>💉 Amrita Vaccine Tracker</h1>
      <div class="search-box">
        <input v-model="searchQuery" type="text" placeholder="🔍 Search by patient or vaccine..." class="search-input" />
      </div>
    </header>

    <div class="main-layout">
      <div class="card form-card">
        <h3>{{ isEditing ? 'Edit Immunization Record' : 'Log New Vaccination' }}</h3>
        
        <div class="form-group">
          <label>Patient Name</label>
          <input v-model="form.patientName" placeholder="Full Name" />
        </div>

        <div class="form-group">
          <label>Vaccine Name</label>
          <input v-model="form.vaccineName" list="vaccine-options" placeholder="e.g. Covaxin, MMR, BCG" />
          <datalist id="vaccine-options">
            <option value="COVID-19 (Covaxin)" />
            <option value="COVID-19 (Covishield)" />
            <option value="COVID-19 (Pfizer)" />
            <option value="COVID-19 (Moderna)" />
            <option value="Hepatitis B" />
            <option value="BCG" />
            <option value="MMR" />
            <option value="Polio (IPV)" />
            <option value="Chickenpox" />
          </datalist>
        </div>

        <div class="form-group">
          <label>Date Administered</label>
          <input type="date" v-model="form.administeredDate" />
        </div>

        <button @click="handleSave" class="btn-primary">
          {{ isEditing ? 'Update Record' : 'Save Record' }}
        </button>
        <button v-if="isEditing" @click="resetForm" class="btn-cancel">Cancel Edit</button>
      </div>

      <div class="card table-card">
        <h3>Patient History</h3>
        <table>
          <thead>
            <tr>
              <th>Patient</th>
              <th>Vaccine</th>
              <th>Date</th>
              <th>Next Due</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="r in filteredRecords" :key="r.id">
              <td><strong>{{ r.patientName }}</strong></td>
              <td><span class="tag">{{ r.vaccineName }}</span></td>
              <td>{{ r.administeredDate }}</td>
              <td class="due-date">{{ r.nextDueDate }}</td>
              <td class="action-buttons">
                <button @click="editRecord(r)" class="btn-edit">✏️</button>
                <button @click="deleteRecord(r.id)" class="btn-delete">🗑️</button>
              </td>
            </tr>
            <tr v-if="filteredRecords.length === 0">
              <td colspan="5" style="text-align: center; color: #999;">No records found.</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import VaccineService from '../services/VaccineService';

// Data State
const records = ref([]);
const searchQuery = ref('');
const isEditing = ref(false);
const currentId = ref(null);
const form = ref({ patientName: '', vaccineName: '', administeredDate: '' });

// 🔎 SEARCH LOGIC: Filters list as you type
const filteredRecords = computed(() => {
  return records.value.filter(r => 
    r.patientName.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
    r.vaccineName.toLowerCase().includes(searchQuery.value.toLowerCase())
  );
});

// Load records from Java Backend
const loadData = async () => {
  try {
    const res = await VaccineService.getRecords();
    records.value = res.data;
  } catch (error) {
    console.error("Error connecting to Backend:", error);
  }
};

// Save or Update Record
const handleSave = async () => {
  if (!form.value.patientName || !form.value.vaccineName || !form.value.administeredDate) {
    alert("Please fill in all fields");
    return;
  }

  if (isEditing.value) {
    await VaccineService.updateRecord(currentId.value, form.value);
  } else {
    await VaccineService.saveRecord(form.value);
  }
  
  resetForm();
  loadData();
};

// Enter Edit Mode
const editRecord = (r) => {
  isEditing.value = true;
  currentId.value = r.id;
  form.value = { ...r }; // Copy data into form
};

// Delete Record
const deleteRecord = async (id) => {
  if (confirm("Are you sure you want to delete this immunization record?")) {
    await VaccineService.deleteRecord(id);
    loadData();
  }
};

// Reset Form
const resetForm = () => {
  isEditing.value = false;
  currentId.value = null;
  form.value = { patientName: '', vaccineName: '', administeredDate: '' };
};

onMounted(loadData);
</script>

<style scoped>
.app-container { max-width: 1100px; margin: 0 auto; padding: 20px; font-family: 'Segoe UI', sans-serif; background-color: #f8fafc; min-height: 100vh; }
header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 30px; border-bottom: 2px solid #e2e8f0; padding-bottom: 15px; }
h1 { color: #1e293b; margin: 0; }

.search-input { padding: 10px 15px; width: 300px; border-radius: 25px; border: 1px solid #cbd5e1; outline: none; }
.search-input:focus { border-color: #3b82f6; box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.1); }

.main-layout { display: grid; grid-template-columns: 350px 1fr; gap: 25px; }
.card { background: white; padding: 25px; border-radius: 12px; box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1); }

.form-group { margin-bottom: 15px; }
label { display: block; margin-bottom: 5px; font-weight: 600; font-size: 0.9em; color: #475569; }
input { width: 100%; padding: 10px; border: 1px solid #d1d5db; border-radius: 6px; box-sizing: border-box; }

.btn-primary { width: 100%; padding: 12px; background: #10b981; color: white; border: none; border-radius: 6px; font-weight: bold; cursor: pointer; transition: 0.2s; }
.btn-primary:hover { background: #059669; }
.btn-cancel { width: 100%; margin-top: 10px; background: #94a3b8; color: white; border: none; padding: 8px; border-radius: 6px; cursor: pointer; }

table { width: 100%; border-collapse: collapse; }
th { text-align: left; padding: 12px; border-bottom: 2px solid #f1f5f9; color: #64748b; font-size: 0.85em; text-transform: uppercase; }
td { padding: 15px 12px; border-bottom: 1px solid #f1f5f9; vertical-align: middle; }

.tag { background: #dcfce7; color: #166534; padding: 4px 10px; border-radius: 20px; font-size: 0.8em; font-weight: 500; }
.due-date { color: #dc2626; font-weight: bold; }

.action-buttons { display: flex; gap: 8px; }
.btn-edit, .btn-delete { border: none; background: #f1f5f9; padding: 8px; border-radius: 6px; cursor: pointer; transition: 0.2s; }
.btn-edit:hover { background: #fef3c7; }
.btn-delete:hover { background: #fee2e2; }

@media (max-width: 800px) {
  .main-layout { grid-template-columns: 1fr; }
}
</style>