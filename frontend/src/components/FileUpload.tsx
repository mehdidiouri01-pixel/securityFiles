import React, { useState } from 'react';
import {
  Box,
  Button,
  CircularProgress,
  Paper,
  Typography,
  Alert,
} from '@mui/material';
import UploadFileIcon from '@mui/icons-material/UploadFile';
import fileService, { FileDto } from '../services/FileService';

interface Props {
  onUploadSuccess: (file: FileDto) => void;
}

const FileUpload: React.FC<Props> = ({ onUploadSuccess }) => {
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const handleFileChange = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;

    setUploading(true);
    setError(null);
    setSuccess(null);

    try {
      const uploaded = await fileService.uploadFile(file);
      setSuccess(`"${file.name}" uploadé avec succès — scan en cours...`);
      onUploadSuccess(uploaded);
    } catch (err) {
      setError("Erreur lors de l'upload. Réessayez.");
    } finally {
      setUploading(false);
      e.target.value = '';
    }
  };

  return (
    <Paper elevation={3} sx={{ p: 4, textAlign: 'center', mb: 4 }}>
      <Typography variant="h5" gutterBottom>
        Uploader un fichier
      </Typography>
      <Typography variant="body2" color="text.secondary" gutterBottom>
        Le fichier sera analysé par l'antivirus avant d'être disponible
      </Typography>

      <Box sx={{ mt: 3 }}>
        <Button
          variant="contained"
          component="label"
          startIcon={uploading ? <CircularProgress size={20} color="inherit" /> : <UploadFileIcon />}
          disabled={uploading}
          size="large"
        >
          {uploading ? 'Upload en cours...' : 'Choisir un fichier'}
          <input type="file" hidden onChange={handleFileChange} />
        </Button>
      </Box>

      {success && <Alert severity="success" sx={{ mt: 2 }}>{success}</Alert>}
      {error && <Alert severity="error" sx={{ mt: 2 }}>{error}</Alert>}
    </Paper>
  );
};

export default FileUpload;