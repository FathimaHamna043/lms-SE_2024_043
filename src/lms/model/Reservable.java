package lms.model;

/**
 * Reservable - a separate contract for items that can be reserved.
 * Only some items qualify (Books, but not DVDs or Magazines), so this
 * capability does not belong on LibraryItem.
 */
public interface Reservable {
    void reserve(Member member);
    void cancelReservation();
    boolean isReserved();
}