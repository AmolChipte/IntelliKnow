package com.intelliknow.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDateTime;

@Entity
public class PdfFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private long size;
    private int pages;
    private LocalDateTime uploadedAt = LocalDateTime.now();

    // Gets the PDF id
    public Long getId() {
        return id;
    }

    // Sets the PDF id
    public void setId(Long id) {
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
