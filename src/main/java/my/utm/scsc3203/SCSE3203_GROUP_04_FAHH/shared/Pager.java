package my.utm.scsc3203.SCSE3203_GROUP_04_FAHH.shared;

import java.util.List;

import org.springframework.web.util.UriComponentsBuilder;

/**
 * One page of a list, plus the links the pager fragment needs.
 * Usage: Pager.of(wallets, page, 10, "/admin/wallets?q=tan&status=all")
 */
public class Pager<T> {

	private final List<T> items;
	private final int page, totalPages, total, from, to;
	private final String baseUrl;

	private Pager(List<T> all, int requestedPage, int size, String baseUrl) {
		this.total = all.size();
		this.totalPages = Math.max(1, (int) Math.ceil(total / (double) size));
		this.page = Math.min(Math.max(1, requestedPage), totalPages);
		int start = (page - 1) * size;
		int end = Math.min(start + size, total);
		this.items = all.subList(start, end);
		this.from = total == 0 ? 0 : start + 1;
		this.to = end;
		this.baseUrl = baseUrl;
	}

	public static <T> Pager<T> of(List<T> all, int page, int size, String baseUrl) {
		return new Pager<>(all, page, size, baseUrl);
	}

	public List<T> getItems() { return items; }
	public int getPage() { return page; }
	public int getTotalPages() { return totalPages; }
	public int getTotal() { return total; }
	public boolean isEmpty() { return total == 0; }
	public boolean isMultiPage() { return totalPages > 1; }
	public boolean hasPrev() { return page > 1; }
	public boolean hasNext() { return page < totalPages; }
	public String getPrevHref() { return hrefFor(page - 1); }
	public String getNextHref() { return hrefFor(page + 1); }

	/** "Showing 1-10 of 16" */
	public String getSummary() { return "Showing " + from + "-" + to + " of " + total; }
	/** "Page 1 of 2" */
	public String getPageLabel() { return "Page " + page + " of " + totalPages; }

	private String hrefFor(int p) {
		return UriComponentsBuilder.fromUriString(baseUrl).replaceQueryParam("page", p).build().toUriString();
	}
}
