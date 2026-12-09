package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Comanda {

    private Integer id;
    private LocalDate data;
    private double total;
    private Client client;
    private List<Producte> productes = new ArrayList<>();

    public Comanda(Integer id, LocalDate data, Client client, List<Producte> productes) {
        this.setId(id);
        this.data = data;
        this.setClient(client);
        this.setProductes(productes);
    }

    public Comanda(LocalDate data, Client client, List<Producte> productes) {
        this.data = data;
        this.setClient(client);
        this.setProductes(productes);
    }


    public Comanda(){};

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        if(id != null){
            this.id = id;
        }
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public List<Producte> getProductes() {
        return productes;
    }

    private void setProductes(List<Producte> productes) {
        if(this.productes == null){this.productes = new ArrayList<Producte>();}
        this.productes = new ArrayList<>(productes);
    }

    public void addProducte(Producte producte) {
        this.productes.add(producte);
    }

    public void calcularTotal(){
        for(Producte producte : productes){
            this.total += producte.getPreu();
        }
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Comanda comanda)) return false;
        return Double.compare(total, comanda.total) == 0 && Objects.equals(id, comanda.id) && Objects.equals(data, comanda.data) && Objects.equals(client, comanda.client) && Objects.equals(productes, comanda.productes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, data, total, client, productes);
    }

    @Override
    public String toString() {
        return "Comanda{" +
                "id=" + id +
                ", data=" + data +
                ", total=" + total +
                ", client=" + client +
                ", productes=" + productes +
                '}';
    }
}
