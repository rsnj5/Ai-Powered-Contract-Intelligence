package com.example.contract_backend.controller;

import com.example.contract_backend.model.Contract;
import com.example.contract_backend.service.ContractService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/contracts")
@CrossOrigin(origins = "http://localhost:5173")
public class ContractController {

    private final ContractService service;

    public ContractController(ContractService service) {
        this.service = service;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Contract upload(@RequestParam("file") MultipartFile file) throws IOException {
        String name = file.getOriginalFilename() == null ? "contract.pdf" : file.getOriginalFilename();
        if (!name.toLowerCase().endsWith(".pdf")) {
            throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Only PDF files are supported");
        }
        return service.uploadAndExtract(name, file.getBytes());
    }

    @GetMapping
    public List<Contract> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public Contract get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping("/{id}/validate")
    public Contract revalidate(@PathVariable Long id) {
        return service.revalidate(id);
    }
}
