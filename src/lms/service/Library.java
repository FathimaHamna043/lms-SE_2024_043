package lms.service;

import lms.model.DVD;
import lms.model.Book;
import lms.model.LibraryItem;
import lms.model.Member;
import lms.model.Loanable;
import lms.model.Reservable;

import java.util.ArrayList;
import java.util.Collections;

import java.util.List;

public class Library {
    private final List<LibraryItem> items = new ArrayList<>();
    private final List<Member> members = new ArrayList<>();

    public void addItem(LibraryItem item) { items.add(item); }
    public void addMember(Member member) { members.add(member); }

    public void listItems() {
        System.out.println("--- Items in the library ---");
        for (LibraryItem item : items) System.out.println(item);
    }

    public void listMembers() {
        System.out.println("--- Registered members ---");
        for (Member member : members) System.out.println(member);
    }

    public void printAllLateFees(int daysLate) {
        System.out.println("--- Late fees if " + daysLate + " day(s) late ---");
        for (LibraryItem item : items)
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
    public void lend(Loanable thing, Member member) {
        thing.loan(member);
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
        List<Member> sorted = new ArrayList<>(members);
        Collections.sort(sorted);
        System.out.println("--- Members ranked by activity ---");
        for (Member m : sorted) {
            System.out.println(m.getName() + " (" + m.getBorrowedCount() + " borrowed)");
        }
    }
    public List<LibraryItem> getItems() { return items; }
    public List<Member> getMembers() { return members; }
}
