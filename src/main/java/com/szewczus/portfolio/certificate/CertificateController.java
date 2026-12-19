package com.szewczus.portfolio.certificate;

import com.szewczus.portfolio.api.CertificatesApi;
import com.szewczus.portfolio.api.model.CertificateResponse;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CertificateController implements CertificatesApi {

    private final CertificateRepository certificateRepository;

    public CertificateController(CertificateRepository certificateRepository) {
        this.certificateRepository = certificateRepository;
    }

    @Override
    public List<CertificateResponse> getCertificates() {
        return certificateRepository.findAllByOrderByIdAsc().stream()
                .map(CertificateController::toResponse)
                .toList();
    }

    private static CertificateResponse toResponse(Certificate certificate) {
        return new CertificateResponse()
                .name(certificate.getName())
                .link(certificate.getLink())
                .alt(certificate.getAlt());
    }
}
