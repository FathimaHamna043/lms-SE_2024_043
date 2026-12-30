package lms.service;

import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.DVD;
import lms.model.Book;
import lms.model.LibraryItem;
import lms.model.Member;
import lms.model.Loanable;
import lms.model.Reservable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Library {
    private final Repository<LibraryItem> items = new Repository<>(LibraryItem::getId);
    private final Repository<Member> members = new Repository<>(Member::getMemberId);

    public void addItem(LibraryItem item) { items.add(item); }
    public void addMember(Member member) { members.add(member); }

    /** True if an item with this id is already in the library. */
    public boolean hasItem(String id) {
        return items.exists(id);
    }
    public void listItems() {
        System.out.println("--- Items in the library ---");
        for (LibraryItem item : items.findAll()) System.out.println(item);
    }

    public void listMembers() {
        System.out.println("--- Registered members ---");
        for (Member member : members.findAll()) System.out.println(member);
    }

    public void printAllLateFees(int daysLate) {
        System.out.println("--- Late fees if " + daysLate + " day(s) late ---");
        for (LibraryItem item : items.findAll())
            System.out.println(item.getTitle() + ": " + item.calculateLateFee(daysLate));
    }

    public void streamIfPossible(LibraryItem item) {
        if (item instanceof DVD dd) {
            System.out.println("Streaming \"" + dd.getTitle() + "\" ("
                    + dd.getDurationMinutes() + " min)...");
        } else {
            System.out.println(item.getTitle() + " cannot be streamed - it isn't a DVD.");
        }
    }
    /** Parameter is the INTERFACE Loanable, so anything loanable works here. */
    public void lend(Loanable thing, Member member) throws ItemNotAvailableException{
        thing.loan(member);
    }
    public Member findMember(String memberId) {
        return members.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));
    }

    public LibraryItem findItem(String itemId) throws ItemNotAvailableException {
        Optional<LibraryItem> found = items.findById(itemId);
        if (found.isEmpty()) {
            throw new ItemNotAvailableException("No item with id '" + itemId + "'");
        }
        return found.get();
    }
    public void borrowItem(String itemId, String memberId) throws ItemNotAvailableException {
        Member member = findMember(memberId);
        LibraryItem item = findItem(itemId);
        lend(item, member);
    }

    public void returnItem(String itemId) throws ItemNotAvailableException {
        findItem(itemId).returnItem();
    }

    /** Checks for the INTERFACE (not Book), so future Reservable classes work unchanged. */
    public void reserveIfPossible(LibraryItem item, Member member) {
        if (item instanceof Reservable r) {
            r.reserve(member);
        } else {
            System.out.println(item.getTitle() + " cannot be reserved.");
        }
    }

    /** Sorts a COPY so the real member list keeps its order. */
    public void printMembersByActivity() {
        List<Member> sorted = members.findAll();
        Collections.sort(sorted);
        System.out.println("--- Members ranked by activity ---");
        for (Member m : sorted) {
            System.out.println(m.getName() + " (" + m.getBorrowedCount() + " borrowed)");
        }
    }
    public List<LibraryItem> getItems() { return items.findAll(); }
    public List<Member> getMembers() { return members.findAll(); }

    public List<LibraryItem> search(String text) {
        String q = text.trim().toLowerCase();
        return items.search(i -> i.getTitle().toLowerCase().contains(q)
                || i.getId().toLowerCase().contains(q)
                || (i instanceof Book b && b.getAuthor().toLowerCase().contains(q)));
    }

    public Map<String, Long> loansPerMember() {
        return items.findAll().stream()
                .filter(LibraryItem::isBorrowed)
                .collect(Collectors.groupingBy(i -> i.getBorrower().getName(),
                        TreeMap::new, Collectors.counting()));
    }

    public List<LibraryItem> availableItems() {
        return items.findAll().stream()
                .filter(i -> !i.isBorrowed())
                .sorted(Comparator.comparing(LibraryItem::getTitle))
                .toList();
    }

    public List<String> borrowedBookTitles() {
        return items.search(i -> i instanceof Book && i.isBorrowed()).stream()
                .map(LibraryItem::getTitle)
                .sorted()
                .toList();
    }
}
