package lms.model;
import lms.exception.ItemNotAvailableException;

/**
 * Loanable - a contract: "anything that can be loaned to a Member".
 * An interface says WHAT must be possible, never HOW.
 */
public interface Loanable {
    void loan(Member member)throws ItemNotAvailableException;;
    void returnItem()throws ItemNotAvailableException;;
}