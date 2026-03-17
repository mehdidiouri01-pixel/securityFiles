package com.securefile.backend.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Socket;

@Service
@Slf4j
public class ClamAVService {

    @Value("${clamav.host}")
    private String host;

    @Value("${clamav.port}")
    private int port;

    private static final int CHUNK_SIZE = 2048;

    public String scanFile(InputStream inputStream) {
        try (Socket socket = new Socket(host, port)) {
            OutputStream out = socket.getOutputStream();

            // Commande INSTREAM de ClamAV
            out.write("zINSTREAM\0".getBytes());

            // Envoi du fichier en chunks
            byte[] buffer = new byte[CHUNK_SIZE];
            int read;
            while ((read = inputStream.read(buffer)) != -1) {
                byte[] size = intToBytes(read);
                out.write(size);
                out.write(buffer, 0, read);
            }

            // Fin de stream
            out.write(new byte[]{0, 0, 0, 0});
            out.flush();

            // Lecture de la réponse
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );
            String response = reader.readLine();
            if (response != null) {
                response = response.replace("\0", "").trim();
            }
            log.info("Réponse ClamAV : {}", response);
            return response;

        } catch (IOException e) {
            log.error("Erreur de connexion à ClamAV : {}", e.getMessage());
            return "ERROR";
        }
    }

    public boolean isClean(String clamavResponse) {
        return clamavResponse != null && clamavResponse.contains("OK");
    }

    public boolean isInfected(String clamavResponse) {
        return clamavResponse != null && clamavResponse.contains("FOUND");
    }

    private byte[] intToBytes(int value) {
        return new byte[]{
                (byte) (value >> 24),
                (byte) (value >> 16),
                (byte) (value >> 8),
                (byte) value
        };
    }
}