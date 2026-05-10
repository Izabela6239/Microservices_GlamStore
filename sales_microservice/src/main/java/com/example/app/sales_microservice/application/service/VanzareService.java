package com.example.app.sales_microservice.application.service;

import com.example.app.sales_microservice.application.exception.ProdusCatalogNotFoundException;
import com.example.app.sales_microservice.application.exception.StocInsuficientException;
import com.example.app.sales_microservice.application.exception.VanzareNotFoundException;
import com.example.app.sales_microservice.application.security.RolUtilizator;
import com.example.app.sales_microservice.application.security.SalesAccessPolicy;
import com.example.app.sales_microservice.domain.model.CatalogProdus;
import com.example.app.sales_microservice.domain.model.ItemVanzare;
import com.example.app.sales_microservice.domain.model.MetodaPlata;
import com.example.app.sales_microservice.domain.model.Vanzare;
import com.example.app.sales_microservice.domain.contract.CatalogProductClient;
import com.example.app.sales_microservice.domain.contract.InventoryClient;
import com.example.app.sales_microservice.domain.contract.VanzareRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class VanzareService {
    private final VanzareRepository vanzareRepository;
    private final CatalogProductClient catalogProductClient;
    private final InventoryClient inventoryClient;
    private final SalesAccessPolicy accessPolicy;

    public VanzareService(
            VanzareRepository vanzareRepository,
            CatalogProductClient catalogProductClient,
            InventoryClient inventoryClient,
            SalesAccessPolicy accessPolicy
    ) {
        this.vanzareRepository = vanzareRepository;
        this.catalogProductClient = catalogProductClient;
        this.inventoryClient = inventoryClient;
        this.accessPolicy = accessPolicy;
    }

    @Transactional
    public Vanzare creeazaVanzare(
            RolUtilizator rol,
            String idAngajat,
            Integer storeFromToken,
            Integer idMagazin,
            MetodaPlata metodaPlata,
            List<ItemCerereVanzare> itemeCerute
    ) {
        accessPolicy.requireEmployeeForStoreOrManager(rol, storeFromToken, idMagazin);

        List<ItemVanzare> iteme = itemeCerute.stream()
                .map(item -> construiesteItemSnapshot(idMagazin, item.idProdus(), item.cantitate()))
                .toList();

        itemeCerute.forEach(item -> inventoryClient.decrementeazaStoc(idMagazin, item.idProdus(), item.cantitate()));

        Vanzare vanzare = new Vanzare(null, LocalDateTime.now(), idAngajat, idMagazin, null, metodaPlata, iteme);
        return vanzareRepository.save(vanzare);
    }

    public Vanzare getVanzare(Long idVanzare) {
        return vanzareRepository.findById(idVanzare)
                .orElseThrow(() -> new VanzareNotFoundException(idVanzare));
    }

    public List<Vanzare> getVanzariMagazin(Integer idMagazin) {
        return vanzareRepository.findByMagazinId(idMagazin);
    }

    public List<Vanzare> getVanzariInterval(LocalDateTime start, LocalDateTime end) {
        return vanzareRepository.findByDateRange(start, end);
    }

    private ItemVanzare construiesteItemSnapshot(Integer idMagazin, Integer idProdus, int cantitate) {
        if (!inventoryClient.confirmaDisponibilitate(idMagazin, idProdus, cantitate)) {
            throw new StocInsuficientException(idProdus);
        }
        CatalogProdus produs = catalogProductClient.findById(idProdus)
                .orElseThrow(() -> new ProdusCatalogNotFoundException(idProdus));
        return new ItemVanzare(null, produs.idProdus(), produs.denumire(), produs.pretVanzare(), cantitate);
    }

    public record ItemCerereVanzare(Integer idProdus, int cantitate) {
    }
}
