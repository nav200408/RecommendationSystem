package com.example.demo.controller;

import com.example.demo.dto.UploadDTO;
import com.example.demo.model.*;
import com.example.demo.service.*;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@RestController
@RequestMapping("/api/matching")
public class MatchingController {

    @Autowired
    private GeminiEmbeddingService embeddingService;

    @Autowired
    private FitnessService fitnessService;
    @Autowired
    private SMPSOService smpsoService;
    @Autowired
    private TextEmbedding textEmbedding;
    @Autowired
    private GaleShapleyService galeShapleyService;

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadExcel(@ModelAttribute UploadDTO uploadDTO) {
        try {
            long startTimeForSystem = System.currentTimeMillis();
            double totalFitness = 0;
            MultipartFile file = uploadDTO.getFile();
            System.out.println("uploading excel...");
            List<Buyer> buyers = new ArrayList<>();
            List<Seller> sellers = new ArrayList<>();
            Workbook workbook = new XSSFWorkbook(file.getInputStream());
            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rowIterator = sheet.iterator();
            while(rowIterator.hasNext()){

                Row row = rowIterator.next();
                if(row.getCell(0).getStringCellValue().equals("Buyer")){
                    continue;
                }
                Buyer buyer = new Buyer();
                buyer.setName(row.getCell(0).getStringCellValue());
//              buyer.setPrice(row.getCell(2).getNumericCellValue());
//              buyer.setMaintenanceCost(row.getCell(3).getNumericCellValue());
//              buyer.setPurchasingTime(row.getCell(4).getNumericCellValue());
                buyer.setNumberOfBedrooms(row.getCell(5).getNumericCellValue());
                buyer.setLocationDescription(row.getCell(6).getStringCellValue());
                buyer.setFacilitiesDescription(row.getCell(7).getStringCellValue());
                buyer.setStyleDescription(row.getCell(8).getStringCellValue());
                buyer.setArea(row.getCell(9).getNumericCellValue());
                Row row2 = rowIterator.next();
                List<Double> weights = new ArrayList<>();
                weights.add(row2.getCell(5).getNumericCellValue());
                weights.add(row2.getCell(6).getNumericCellValue());
                weights.add(row2.getCell(7).getNumericCellValue());
                weights.add(row2.getCell(8).getNumericCellValue());
                weights.add(row2.getCell(9).getNumericCellValue());
                buyer.setWeights(weights);
                Row row3 = rowIterator.next();
                buyer.setPrice(row3.getCell(2).getNumericCellValue());
                buyer.setMaintenanceCost(row3.getCell(3).getNumericCellValue());
                buyer.setPurchasingTime(row3.getCell(4).getNumericCellValue());
                buyers.add(buyer);
            }
            Sheet sheet2 = workbook.getSheetAt(1);
            Iterator<Row> rowIterator2 = sheet2.iterator();
            while(rowIterator2.hasNext()){

                Row row = rowIterator2.next();
                System.out.println(row.getCell(0).getStringCellValue());
                System.out.println(row.getRowNum());
                if(row.getCell(0).getStringCellValue().equals("Seller")){
                    continue;
                }
                Seller seller = new Seller();
                seller.setName(row.getCell(0).getStringCellValue());
                seller.setPrice(row.getCell(2).getNumericCellValue());
                seller.setMaintenanceCost(row.getCell(3).getNumericCellValue());
                seller.setPurchasingTime(row.getCell(4).getNumericCellValue());
                Row row2 = rowIterator2.next();
                List<Double> weights = new ArrayList<>();
                weights.add(row2.getCell(2).getNumericCellValue());
                weights.add(row2.getCell(3).getNumericCellValue());
                weights.add(row2.getCell(4).getNumericCellValue());
                seller.setWeights(weights);
                Row row3 = rowIterator2.next();
                seller.setNumberOfBedrooms(row3.getCell(5).getNumericCellValue());
                seller.setLocationDescription(row3.getCell(6).getStringCellValue());
                seller.setFacilitiesDescription(row3.getCell(7).getStringCellValue());
                seller.setStyleDescription(row3.getCell(8).getStringCellValue());
                seller.setArea(row.getCell(9).getNumericCellValue());
                sellers.add(seller);

            }
            System.out.println("excel is done.");
            long startTimeForTextEmbedding = System.nanoTime();
            System.out.println("generate embedding...");
            for (Buyer buyer : buyers) {
                buyer.setLocationEmbedding(textEmbedding.getEmbedding(buyer.getLocationDescription()));
                buyer.setFacilitiesEmbedding(textEmbedding.getEmbedding(buyer.getFacilitiesDescription()));
                buyer.setStyleEmbedding(textEmbedding.getEmbedding(buyer.getStyleDescription()));
            }

            for (Seller seller : sellers) {
                seller.setLocationEmbedding(textEmbedding.getEmbedding(seller.getLocationDescription()));
                seller.setFacilitiesEmbedding(textEmbedding.getEmbedding(seller.getFacilitiesDescription()));
                seller.setStyleEmbedding(textEmbedding.getEmbedding(seller.getStyleDescription()));
            }
            long endTimeForTextEmbedding = System.nanoTime();
            long duration = (endTimeForTextEmbedding - startTimeForTextEmbedding) / 1_000_000_000;
            System.out.println("generate embedding done : "+ duration);

            List<ParticipantBuyer> pBuyers = new ArrayList<>();
            for(int i =0; i< buyers.size();i++){
                List<Seller> bestSellers = smpsoService.Smpso(buyers.get(i), sellers);
                ParticipantBuyer participant = new ParticipantBuyer(buyers.get(i),bestSellers);
                pBuyers.add(participant);
                System.out.println(buyers.get(i).getName()+" results:");
                for (Seller s : bestSellers) {
                    double score = fitnessService.fitness(buyers.get(i), s);
                    totalFitness += score;
                    System.out.println("Selected Seller: " + s.getName() +
                            " | Buyer→Seller: " + score);
                }
            }
            System.out.println(pBuyers.size());
            List<ParticipantSeller> pSellers = new ArrayList<>();
            for(int i =0; i< sellers.size();i++){
                List<Buyer> bestBuyers = smpsoService.Smpso(sellers.get(i), buyers);
                ParticipantSeller participantSeller = new ParticipantSeller(sellers.get(i),bestBuyers);
                pSellers.add(participantSeller);
                System.out.println(sellers.get(i).getName()+" results:");
                for (Buyer b : bestBuyers) {
                    double score = fitnessService.fitnessStoB(sellers.get(i), b);
                    totalFitness += score;
                    System.out.println("Selected Buyer: " + b.getName() +
                            " | Buyer→Seller: " + score);
                }
            }

            System.out.println("Gale-shapley stage start...");
            List<MatchResult> matchResults = galeShapleyService.stableMatchingWithFitness(pBuyers, pSellers);


            System.out.println("Result Size: " + matchResults.size());

            for(int i = 0; i < matchResults.size(); i++){
                // FIX: Wrap the toString() call in System.out.println
                System.out.println(matchResults.get(i).toString());
            }
            byte[] excelFile = MatchResultExcelExporter.export(matchResults);

            String uploadDir = "uploads";
            Files.createDirectories(Paths.get(uploadDir));

            String filename = "matching_results_" + UUID.randomUUID() + ".xlsx";

            Path filePath = Paths.get(uploadDir, filename);
            Files.write(filePath, excelFile);
            long endTimeForSystem = System.currentTimeMillis();
            long runningTime = endTimeForSystem-startTimeForSystem;
            Map<String, Object> response = new HashMap<>();
            response.put("filename", filename);
            response.put("status", "success");
            response.put("runningTime",runningTime);
            response.put("total fitness", totalFitness);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @GetMapping("/test")
    public String test() {
        return "Matching API is working!";
    }
}