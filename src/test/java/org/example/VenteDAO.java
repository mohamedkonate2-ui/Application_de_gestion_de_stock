package org.example;

import org.example.model.Vente;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class VenteDAO {

    private List<Vente> ventes;
    private int nextId;

    public VenteDAO() {
        this.ventes = new ArrayList<>();
        this.nextId = 1;
    }

    public Vente create(Vente vente) {
        if (vente == null) {
            throw new IllegalArgumentException("La vente ne peut pas être null");
        }
        vente.setId(nextId++);
        ventes.add(vente);
        return vente;
    }

    public Optional<Vente> findById(int id) {
        return ventes.stream()
                .filter(v -> v.getId() == id)
                .findFirst();
    }

    public List<Vente> findAll() {
        return new ArrayList<>(ventes);
    }

    public List<Vente> findByProduct(String nomProduit) {
        return ventes.stream()
                .filter(v -> v.getNomProduit().equalsIgnoreCase(nomProduit))
                .collect(Collectors.toList());
    }

    public List<Vente> findByDate(LocalDate date) {
        return ventes.stream()
                .filter(v -> v.getDateVente().toLocalDate().equals(date))
                .collect(Collectors.toList());
    }

    public List<Vente> findByDateRange(LocalDateTime debut, LocalDateTime fin) {
        return ventes.stream()
                .filter(v -> !v.getDateVente().isBefore(debut) &&
                        !v.getDateVente().isAfter(fin))
                .collect(Collectors.toList());
    }

    public boolean delete(int id) {
        return ventes.removeIf(v -> v.getId() == id);
    }

    public double calculateTotalRevenue() {
        return ventes.stream()
                .mapToDouble(Vente::getMontantTotal)
                .sum();
    }

    public double calculateRevenueByProduct(String nomProduit) {
        return ventes.stream()
                .filter(v -> v.getNomProduit().equalsIgnoreCase(nomProduit))
                .mapToDouble(Vente::getMontantTotal)
                .sum();
    }

    public double calculateRevenueByPeriod(LocalDateTime debut, LocalDateTime fin) {
        return findByDateRange(debut, fin).stream()
                .mapToDouble(Vente::getMontantTotal)
                .sum();
    }

    public List<String> getTopSellingProducts(int limit) {
        return ventes.stream()
                .collect(Collectors.groupingBy(
                        Vente::getNomProduit,
                        Collectors.summingInt(Vente::getQuantite)
                ))
                .entrySet().stream()
                .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                .limit(limit)
                .map(e -> e.getKey())
                .collect(Collectors.toList());
    }

    public int count() {
        return ventes.size();
    }
}