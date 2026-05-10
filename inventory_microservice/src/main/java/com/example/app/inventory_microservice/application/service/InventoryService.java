package com.example.app.inventory_microservice.application.service;

import com.example.app.inventory_microservice.application.exception.MagazinNotFoundException;
import com.example.app.inventory_microservice.application.exception.ProdusCatalogNotFoundException;
import com.example.app.inventory_microservice.application.exception.StocNotFoundException;
import com.example.app.inventory_microservice.application.security.InventoryAccessPolicy;
import com.example.app.inventory_microservice.application.security.RolUtilizator;
import com.example.app.inventory_microservice.domain.model.CatalogProdus;
import com.example.app.inventory_microservice.domain.model.Magazin;
import com.example.app.inventory_microservice.domain.model.ProdusInventar;
import com.example.app.inventory_microservice.domain.model.Stoc;
import com.example.app.inventory_microservice.domain.model.StocFilter;
import com.example.app.inventory_microservice.domain.model.SortareInventar;
import com.example.app.inventory_microservice.domain.contract.CatalogProductClient;
import com.example.app.inventory_microservice.domain.contract.MagazinRepository;
import com.example.app.inventory_microservice.domain.contract.StocRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class InventoryService {
    private final StocRepository stocRepository;
    private final MagazinRepository magazinRepository;
    private final CatalogProductClient catalogProductClient;
    private final InventoryAccessPolicy accessPolicy;

    public InventoryService(
            StocRepository stocRepository,
            MagazinRepository magazinRepository,
            CatalogProductClient catalogProductClient,
            InventoryAccessPolicy accessPolicy
    ) {
        this.stocRepository = stocRepository;
        this.magazinRepository = magazinRepository;
        this.catalogProductClient = catalogProductClient;
        this.accessPolicy = accessPolicy;
    }

    public List<ProdusInventar> getProduseDinMagazin(Integer idMagazin, StocFilter filter, SortareInventar sortare) {
        Magazin magazin = getMagazinOrThrow(idMagazin);
        List<CatalogProdus> produseCatalog = catalogProductClient.findAll(filter, sortare);
        Map<Integer, CatalogProdus> produseById = produseCatalog.stream()
                .collect(Collectors.toMap(CatalogProdus::idProdus, Function.identity()));

        List<Stoc> stocuri = stocRepository.findByMagazinIdAndProdusIdIn(idMagazin, produseById.keySet());
        return stocuri.stream()
                .filter(stoc -> filter == null || filter.disponibil() == null || stoc.isDisponibil() == filter.disponibil())
                .map(stoc -> new ProdusInventar(produseById.get(stoc.getIdProdus()), magazin, stoc))
                .filter(produsInventar -> produsInventar.produs() != null)
                .sorted(comparator(sortare))
                .toList();
    }

    public List<ProdusInventar> getMagazineUndeEsteDisponibil(Integer idProdus) {
        CatalogProdus produs = catalogProductClient.findById(idProdus)
                .orElseThrow(() -> new ProdusCatalogNotFoundException(idProdus));
        return stocRepository.findByProdusId(idProdus)
                .stream()
                .filter(Stoc::isDisponibil)
                .filter(stoc -> stoc.getCantitate() > 0)
                .map(stoc -> new ProdusInventar(produs, getMagazinOrThrow(stoc.getIdMagazin()), stoc))
                .toList();
    }

    public ProdusInventar getStatusStoc(Integer idMagazin, Integer idProdus) {
        Magazin magazin = getMagazinOrThrow(idMagazin);
        CatalogProdus produs = catalogProductClient.findById(idProdus)
                .orElseThrow(() -> new ProdusCatalogNotFoundException(idProdus));
        Stoc stoc = stocRepository.findByMagazinIdAndProdusId(idMagazin, idProdus)
                .orElseThrow(() -> new StocNotFoundException(idMagazin, idProdus));
        return new ProdusInventar(produs, magazin, stoc);
    }

    public boolean esteDisponibil(Integer idMagazin, Integer idProdus, int cantitate) {
        return stocRepository.findByMagazinIdAndProdusId(idMagazin, idProdus)
                .filter(Stoc::isDisponibil)
                .map(stoc -> stoc.getCantitate() >= cantitate)
                .orElse(false);
    }

    @Transactional
    public ProdusInventar actualizeazaStoc(RolUtilizator rol, Integer storeFromToken, Integer idMagazin, Integer idProdus, int cantitate) {
        accessPolicy.requireEmployeeForStoreOrManager(rol, storeFromToken, idMagazin);
        Magazin magazin = getMagazinOrThrow(idMagazin);
        CatalogProdus produs = catalogProductClient.findById(idProdus)
                .orElseThrow(() -> new ProdusCatalogNotFoundException(idProdus));
        Stoc existent = stocRepository.findByMagazinIdAndProdusId(idMagazin, idProdus)
                .orElse(new Stoc(null, idMagazin, idProdus, 0, false, LocalDateTime.now()));
        Stoc salvat = stocRepository.save(existent.actualizeazaCantitate(cantitate));
        return new ProdusInventar(produs, magazin, salvat);
    }

    @Transactional
    public ProdusInventar decrementeazaStoc(Integer idMagazin, Integer idProdus, int cantitate) {
        Magazin magazin = getMagazinOrThrow(idMagazin);
        CatalogProdus produs = catalogProductClient.findById(idProdus)
                .orElseThrow(() -> new ProdusCatalogNotFoundException(idProdus));
        Stoc existent = stocRepository.findByMagazinIdAndProdusId(idMagazin, idProdus)
                .orElseThrow(() -> new StocNotFoundException(idMagazin, idProdus));
        Stoc salvat = stocRepository.save(existent.decrementeazaCantitate(cantitate));
        return new ProdusInventar(produs, magazin, salvat);
    }

    private Magazin getMagazinOrThrow(Integer idMagazin) {
        return magazinRepository.findById(idMagazin)
                .orElseThrow(() -> new MagazinNotFoundException(idMagazin));
    }

    private Comparator<ProdusInventar> comparator(SortareInventar sortare) {
        return switch (sortare == null ? SortareInventar.DENUMIRE_ASC : sortare) {
            case PRET_ASC -> Comparator.comparing(produs -> produs.produs().pretVanzare());
            case PRET_DESC -> Comparator.comparing((ProdusInventar produs) -> produs.produs().pretVanzare()).reversed();
            case DENUMIRE_ASC -> Comparator.comparing(produs -> produs.produs().denumire().toLowerCase());
        };
    }
}
