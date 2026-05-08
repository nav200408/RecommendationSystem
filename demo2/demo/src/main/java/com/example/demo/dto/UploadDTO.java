package com.example.demo.dto;

import org.springframework.web.multipart.MultipartFile;

public class UploadDTO {
    private int swarmSize;
    private int maxIter;
    private int archiveSize;
    private int dimensions;
    private MultipartFile file;

    public UploadDTO() {
    }

    public UploadDTO(int swarmSize, int maxIter, int archiveSize, int dimensions, MultipartFile file) {
        this.swarmSize = swarmSize;
        this.maxIter = maxIter;
        this.archiveSize = archiveSize;
        this.dimensions = dimensions;
        this.file = file;
    }

    public int getSwarmSize() {
        return swarmSize;
    }

    public void setSwarmSize(int swarmSize) {
        this.swarmSize = swarmSize;
    }

    public int getMaxIter() {
        return maxIter;
    }

    public void setMaxIter(int maxIter) {
        this.maxIter = maxIter;
    }

    public int getArchiveSize() {
        return archiveSize;
    }

    public void setArchiveSize(int archiveSize) {
        this.archiveSize = archiveSize;
    }

    public int getDimensions() {
        return dimensions;
    }

    public void setDimensions(int dimensions) {
        this.dimensions = dimensions;
    }

    public MultipartFile getFile() {
        return file;
    }

    public void setFile(MultipartFile file) {
        this.file = file;
    }
}
