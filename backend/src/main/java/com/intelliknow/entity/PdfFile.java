package com.intelliknow.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
public class PdfFile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;
    private long size;
    private int pages;
    private LocalDateTime uploadedAt = LocalDateTime.now();

    // Gets the PDF id
    public UUID getId() {
        return id;
    }

    // Sets the PDF id
    public void setId(UUID id) {
        this.id = id;
    }

    // Gets the file name
    public String getName() {
        return name;
    }

    // Sets the file name
    public void setName(String name) {
        this.name = name;
    }

    // Gets the file size in bytes
    public long getSize() {
        return size;
    }

    // Sets the file size in bytes
    public void setSize(long size) {
        this.size = size;
    }

    // Gets how many pages have text
    public int getPages() {
        return pages;
    }

    // Sets how many pages have text
    public void setPages(int pages) {
        this.pages = pages;
    }

    // Gets the date and time of upload
    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }
}
