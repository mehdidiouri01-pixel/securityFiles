import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api/files';

export interface FileDto {
  id: string;
  originalFilename: string;
  contentType: string;
  fileSize: number;
  scanStatus: 'PENDING' | 'SCANNING' | 'CLEAN' | 'INFECTED' | 'ERROR';
  scanResult: string;
  uploadedAt: string;
  scannedAt: string;
}

const fileService = {
  uploadFile: async (file: File): Promise<FileDto> => {
    const formData = new FormData();
    formData.append('file', file);
    const response = await axios.post<FileDto>(`${API_BASE_URL}/upload`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
    return response.data;
  },

  getAllFiles: async (): Promise<FileDto[]> => {
    const response = await axios.get<FileDto[]>(API_BASE_URL);
    return response.data;
  },

  getFileById: async (id: string): Promise<FileDto> => {
    const response = await axios.get<FileDto>(`${API_BASE_URL}/${id}`);
    return response.data;
  },

  downloadFile: async (id: string, filename: string): Promise<void> => {
    const response = await axios.get(`${API_BASE_URL}/${id}/download`, {
      responseType: 'blob',
    });
    const url = window.URL.createObjectURL(new Blob([response.data]));
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', filename);
    document.body.appendChild(link);
    link.click();
    link.remove();
  },
};

export default fileService;