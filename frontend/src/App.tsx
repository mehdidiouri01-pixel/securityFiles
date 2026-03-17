import React, { useState, useEffect, useCallback } from 'react';
import { Container, Typography, Box, IconButton, Tooltip } from '@mui/material';
import RefreshIcon from '@mui/icons-material/Refresh';
import FileUpload from './components/FileUpload';
import FileList from './components/FileList';
import fileService, { FileDto } from './services/FileService';

function App() {
  const [files, setFiles] = useState<FileDto[]>([]);

  const loadFiles = useCallback(async () => {
    try {
      const data = await fileService.getAllFiles();
      setFiles(data);
    } catch (err) {
      console.error('Erreur chargement fichiers', err);
    }
  }, []);

  useEffect(() => {
    loadFiles();
    const interval = setInterval(loadFiles, 5000);
    return () => clearInterval(interval);
  }, [loadFiles]);

  const handleUploadSuccess = (file: FileDto) => {
    setFiles((prev) => [file, ...prev]);
  };

  return (
    <Container maxWidth="lg" sx={{ py: 4 }}>
      <Box sx={{ display: 'flex', alignItems: 'center', mb: 4 }}>
        <Typography variant="h4" component="h1" sx={{ flexGrow: 1 }}>
          🔐 Coffre Numérique
        </Typography>
        <Tooltip title="Rafraîchir">
          <IconButton onClick={loadFiles} color="primary">
            <RefreshIcon />
          </IconButton>
        </Tooltip>
      </Box>

      <FileUpload onUploadSuccess={handleUploadSuccess} />
      <FileList files={files} />
    </Container>
  );
}

export default App;