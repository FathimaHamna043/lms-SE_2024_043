package lms.model;
import lms.exception.ItemNotAvailableException;

public abstract class LibraryItem implements Loanable{
    private String id;
    private String title;
    private boolean isBorrowed;
    private Member borrower; // needed to free the slot on return

    public LibraryItem(String id, String title) {
        setId(id);
        setTitle(title);
        isBorrowed = false;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public boolean isBorrowed() { return isBorrowed; }

    public void setId(String id) {
        if (id == null || id.trim().isEmpty())
            throw new IllegalArgumentException("Id cannot be blank");
        this.id = id;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty())
            throw new IllegalArgumentException("Title cannot be blank");
        this.title = title;
    }
    // ---- Loanable contract ----

    @Override
    public void loan(Member member) throws ItemNotAvailableException{
        if (isBorrowed) {
            throw new ItemNotAvailableException(title + " is already on loan.");
        } else if (member.getBorrowedCount() >= member.getMaxBorrowLimit()) {
            throw new ItemNotAvailableException(member.getName() + " has reached the limit of "
                    + member.getMaxBorrowLimit() + " items.");
        } else {
            isBorrowed = true;
            borrower = member;
            member.incrementBorrowedCount();
            System.out.println(title + " loaned to " + member.getName());
        }
    }

    @Override
    public void returnItem() throws ItemNotAvailableException{
        if (!isBorrowed) {
            throw new ItemNotAvailableException(title + " is not on loan.");
        }
        borrower.decrementBorrowedCount();
        borrower = null;
        isBorrowed = false;
        System.out.println(title + " returned.");
    }

    /** No body: each subclass MUST define its own late-fee rule. */
    public void borrowItem() { isBorrowed = true; }
    public abstract double calculateLateFee(int daysLate) ;

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{id='" + id + "', title='" + title + "', borrowed=" + isBorrowed + "}";
    }
}
