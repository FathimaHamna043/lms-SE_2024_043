package lms;
import lms.model.Book;
import lms.model.DVD;
import lms.model.Staff;
import lms.model.Student;
import lms.service.Library;
import lms.model.Magazine;

public class Main {
    public static void main(String[] args) {
        Library library = new Library();

        Book b1 = new Book("B001", "Clean Code", "Robert C. Martin");
        Book b2 = new Book("B002", "Effective Java", "Joshua Bloch");
        DVD d1 = new DVD("D001", "Introduction to Algorithms",120);
        Magazine mag = new Magazine("G001", "Software Weekly", 42);

        library.addItem(b1);
        library.addItem(b2);
        library.addItem(d1);
        library.addItem(mag);

        Student nadeesha = new Student("M001", "Nadeesha Perera");
        Staff kasun = new Staff("M002", "Mr. Kasun Silva");
        library.addMember(nadeesha);
        library.addMember(kasun);

        // Abstract method: three classes, three different fee rules
        library.printAllLateFees(3);

        // Loanable interface
        System.out.println("--- Loans ---");
        library.lend(b1, nadeesha);
        library.lend(b2, kasun);   // refused: already on loan
        library.lend(d1, kasun);
        library.lend(mag, kasun);

        // Reservable interface: only Book qualifies
        System.out.println("--- Reservations ---");
        library.reserveIfPossible(b2, kasun);
        library.reserveIfPossible(d1, nadeesha);

        // Comparable
        library.printMembersByActivity();
    }

}
