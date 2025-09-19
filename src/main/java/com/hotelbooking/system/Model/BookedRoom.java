package com.hotelbooking.system.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "booked_rooms")
public class BookedRoom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "guest_FullName")
    private String guestName;

    @Column(name = "guest_Email")
    private String guestEmail;

    @Column(name = "check_In")
    private LocalDate checkInDate;

    @Column(name = "check_Out")
    private LocalDate checkOutDate;

    @Column(name = "adults")
    private int noOfAdults;

    @Column(name = "children")
    private int noOfChildren;

    @Column(name = "total_guests")
    private int totalNoOfGuests;

    @Column(name = "confirmation_code")
    private String bookingConfirmationCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id")
    private Room room;

    public void calculateTotalNoOfGuests(){
        this.totalNoOfGuests = this.noOfAdults + this.noOfChildren;
    }

    public void setNumOfChildren(int children){
        this.noOfChildren = children;
        calculateTotalNoOfGuests();
    }

    public void setNumOfAdults(int adults){
        this.noOfAdults = adults;
        calculateTotalNoOfGuests();
    }
}
