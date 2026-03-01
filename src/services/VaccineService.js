import axios from 'axios';

const API_URL = "http://localhost:8080/api/vaccines";

export default {
    getRecords() {
        return axios.get(API_URL);
    },
    saveRecord(record) {
        return axios.post(API_URL, record);
    },
    // NEW: Update existing record
    updateRecord(id, record) {
        return axios.put(`${API_URL}/${id}`, record);
    },
    // NEW: Delete record
    deleteRecord(id) {
        return axios.delete(`${API_URL}/${id}`);
    }
};