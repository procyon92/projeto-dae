package pt.ipleiria.estg.dei.ei.dae.backend_projeto2526.dtos;

import java.util.List;

public class PaginatedDTO<T> {
    
    // A lista de registos (ex: UserDTO, ProductDTO)
    private List<T> data;
    
    // Metadados para o Frontend desenhar a interface
    private long totalItems;    // Total de registos na BD (ex: 55)
    private int totalPages;     // Total de páginas calculadas (ex: 6)
    private int currentPage;    // Página atual (ex: 1)
    private int itemsPerPage;   // Limite por página (ex: 10)

    public PaginatedDTO() {
    }

    public PaginatedDTO(List<T> data, long totalItems, int currentPage, int itemsPerPage) {
        this.data = data;
        this.totalItems = totalItems;
        this.currentPage = currentPage;
        this.itemsPerPage = itemsPerPage;
        
        // Cálculo automático do total de páginas
        // Exemplo: 55 itens / 10 por página = 5.5 -> arredonda para cima = 6 páginas
        if (itemsPerPage > 0) {
            this.totalPages = (int) Math.ceil((double) totalItems / itemsPerPage);
        } else {
            this.totalPages = 0;
        }
    }

    // Getters e Setters obrigatórios para serialização JSON
    public List<T> getData() {
        return data;
    }

    public void setData(List<T> data) {
        this.data = data;
    }

    public long getTotalItems() {
        return totalItems;
    }

    public void setTotalItems(long totalItems) {
        this.totalItems = totalItems;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(int currentPage) {
        this.currentPage = currentPage;
    }

    public int getItemsPerPage() {
        return itemsPerPage;
    }

    public void setItemsPerPage(int itemsPerPage) {
        this.itemsPerPage = itemsPerPage;
    }
}