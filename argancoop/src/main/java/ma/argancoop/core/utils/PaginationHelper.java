package ma.argancoop.core.utils;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;

public class PaginationHelper<T> {

    private final FilteredList<T> source;
    private final ObservableList<T> pageView = FXCollections.observableArrayList();

    private int pageSize = 50;
    private int currentPage = 0;

    public PaginationHelper(FilteredList<T> source) {
        this.source = source;
        source.addListener((javafx.collections.ListChangeListener<T>) c -> navigate(0));
        navigate(0);
    }

    public PaginationHelper(FilteredList<T> source, int pageSize) {
        this.source = source;
        this.pageSize = pageSize;
        source.addListener((javafx.collections.ListChangeListener<T>) c -> navigate(0));
        navigate(0);
    }

    public ObservableList<T> getPageView() {
        return pageView;
    }

    public void navigate(int page) {
        if (source == null || source.isEmpty()) {
            currentPage = 0;
            pageView.clear();
            return;
        }
        int totalPages = getTotalPages();
        currentPage = Math.max(0, Math.min(page, totalPages - 1));
        int from = currentPage * pageSize;
        int totalSize = source.size();
        int to = Math.min(from + pageSize, totalSize);
        if (from >= totalSize) {
            currentPage = 0;
            from = 0;
            to = Math.min(pageSize, totalSize);
        }
        pageView.clear();
        for (int i = from; i < to; i++) {
            pageView.add(source.get(i));
        }
    }

    public void previous() {
        if (currentPage > 0) navigate(currentPage - 1);
    }

    public void next() {
        if (currentPage < getTotalPages() - 1) navigate(currentPage + 1);
    }

    public void refresh() {
        navigate(currentPage);
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        if (pageSize > 0) {
            this.pageSize = pageSize;
            navigate(0);
        }
    }

    public int getTotalPages() {
        if (source == null || source.isEmpty() || pageSize <= 0) return 1;
        return (int) Math.ceil((double) source.size() / pageSize);
    }

    public int getTotalCount() {
        return source != null ? source.size() : 0;
    }

    public boolean isFirstPage() {
        return currentPage <= 0;
    }

    public boolean isLastPage() {
        return currentPage >= getTotalPages() - 1;
    }

    public String getPageText() {
        int total = getTotalPages();
        return "Page " + (currentPage + 1) + " / " + total;
    }

    public String getSummaryText() {
        if (source == null || source.isEmpty()) return "0 résultat(s)";
        int total = source.size();
        int from = currentPage * pageSize + 1;
        int to = Math.min((currentPage + 1) * pageSize, total);
        return from + "–" + to + " / " + total + " résultat(s)";
    }
}
