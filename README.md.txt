# Cinema Booking System 

A high-quality JavaFX desktop application designed to solve real-world cinema ticket management and booking challenges. Built with a client-server architecture using TCP Sockets.

##  Key Features
* **Role-Based Access:** Dedicated interfaces for both **Customers** (with wallet balance and VIP tiers) and **Admins** (to add/cancel shows, edit times, and update pricing).
* **Real-time Networking:** Communication over TCP Sockets between separate running Client and Server programs.
* **Concurrent Bookings:** Multi-threaded server supporting multiple clients simultaneously without performance drops.
* **Robust Error Handling:** Customized exceptions ensuring the application handles edge cases (like seat conflicts or insufficient funds) gracefully.

##  Built With
* **Language:** Java (JDK 17+)
* **GUI Framework:** JavaFX & Scene Builder
* **Networking:** Java Sockets (TCP)

##  How to Run
1. Clone the repository.
2. Run the Server program first to start listening for client connections.
3. Launch the Client JavaFX application.