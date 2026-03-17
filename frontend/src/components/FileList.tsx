import React from 'react';
import {
  Paper,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Typography,
  Chip,
  IconButton,
  Tooltip,
} from '@mui/material';
import DownloadIcon from '@mui/icons-material/Download';
import { FileDto } from '../services/FileService';
import fileService from '../services/FileService';

interface Props {
  files: FileDto[];
}

const getStatusChip = (status: FileDto['scanStatus']) => {
  switch (status) {
    case 'CLEAN':
      return <Chip label="Sain" color="success" size="small" />;
    case 'INFECTED':
      return <Chip label="Infecté" color="error" size="small" />;
    case 'SCANNING':
      return <Chip label="En cours..." color="warning" size="small" />;
    case 'PENDING':
      return <Chip label="En attente" color="default" size="small" />;
    case 'ERROR':
      return <Chip label="Erreur" color="error" size="small" />;
  }
};

const formatSize = (bytes: number): string => {
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
  return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
};

const FileList: React.FC<Props> = ({ files }) => {
  const handleDownload = async (file: FileDto) => {
    try {
      await fileService.downloadFile(file.id, file.originalFilename);
    } catch (err) {
      alert('Téléchargement impossible — fichier non disponible.');
    }
  };

  return (
    <Paper elevation={3} sx={{ p: 3 }}>
      <Typography variant="h5" gutterBottom>
        Fichiers ({files.length})
      </Typography>

      {files.length === 0 ? (
        <Typography color="text.secondary" sx={{ textAlign: 'center', py: 4 }}>
          Aucun fichier uploadé pour l'instant
        </Typography>
      ) : (
        <TableContainer>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell><strong>Nom du fichier</strong></TableCell>
                <TableCell><strong>Type</strong></TableCell>
                <TableCell><strong>Taille</strong></TableCell>
                <TableCell><strong>Statut scan</strong></TableCell>
                <TableCell><strong>Date upload</strong></TableCell>
                <TableCell><strong>Action</strong></TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {files.map((file) => (
                <TableRow key={file.id}>
                  <TableCell>{file.originalFilename}</TableCell>
                  <TableCell>{file.contentType}</TableCell>
                  <TableCell>{formatSize(file.fileSize)}</TableCell>
                  <TableCell>{getStatusChip(file.scanStatus)}</TableCell>
                  <TableCell>
                    {new Date(file.uploadedAt).toLocaleString('fr-FR')}
                  </TableCell>
                  <TableCell>
                    <Tooltip title={
                      file.scanStatus === 'CLEAN'
                        ? 'Télécharger'
                        : 'Non disponible'
                    }>
                      <span>
                        <IconButton
                          onClick={() => handleDownload(file)}
                          disabled={file.scanStatus !== 'CLEAN'}
                          color="primary"
                        >
                          <DownloadIcon />
                        </IconButton>
                      </span>
                    </Tooltip>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      )}
    </Paper>
  );
};

export default FileList;