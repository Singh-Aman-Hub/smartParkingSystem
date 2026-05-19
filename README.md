<h1>Smart Parking System</h1>

<p>The Smart Parking System is a robust backend application designed to automate and manage parking lot operations. Built on the Spring Boot framework, it facilitates vehicle registration, dynamic parking spot allocation, billing, and comprehensive reporting. The platform serves as a complete solution for efficiently monitoring parking capacity and revenue.</p>

<hr>

<h2>Platform Capabilities</h2>

<ul>
    <li><strong>Vehicle Management:</strong> Register new vehicles and search for existing vehicles in the system.</li>
    <li><strong>Dynamic Allocation:</strong> Allocate parking spots tailored to vehicle types using intelligent algorithms (First-Fit and Best-Fit strategies).</li>
    <li><strong>Billing & Checkout:</strong> Automatically generate detailed bills based on parking duration and standard hourly rates upon vehicle exit.</li>
    <li><strong>Real-time Tracking:</strong> Track active parking sessions, spot occupancy statuses, and historically released vehicles.</li>
    <li><strong>Reporting:</strong> Generate operational insights, including floor occupancy rates and total revenue categorized by vehicle type.</li>
    <li><strong>Interactive Interface:</strong> Includes a fully functional Command Line Interface (CLI) that runs concurrently with the Spring Boot server for direct administration.</li>
</ul>

<hr>

<h2>Core Functions</h2>

<h3>Register Vehicle</h3>
<p>Creates a new vehicle record
 with owner name, phone number, vehicle number, and vehicle type (BIKE, CAR, TRUCK).</p>
<p><em><img width="1680" height="1050" alt="Screenshot 2026-05-19 at 3 52 51 PM" src="https://github.com/user-attachments/assets/a7716ad7-ee28-46e4-afb5-50ed7879fe0e" /></em></p>

<h3>Find Vehicle</h3>
<p>Queries the database to retrieve owner details and check if a specific vehicle is currently parked.</p>
<p><em>[Screenshot Placeholder: Find Vehicle - Please replace with your image]</em></p>

<h3>Park Vehicle</h3>
<p>Assigns an available parking spot to a vehicle based on the selected allocation strategy. Logs the entry timestamp and generates an active parking record.</p>


<h3>Release Vehicle</h3>
<p>Ends a vehicle's parking session, computes the total duration, calculates the final amount due, updates the spot status to available, and generates a bill.</p>
<p><em><img width="1680" height="1050" alt="Screenshot 2026-05-19 at 3 54 02 PM" src="https://github.com/user-attachments/assets/b9d082ae-6bd8-4592-b128-e47b579d1a6c" />
</em></p>

<h3>Most Occupied Floors</h3>
<p>Analyzes current parking data to list floor-wise occupancy rates, highlighting areas with the highest utilization.</p>


<h3>Revenue by Vehicle</h3>
<p>Aggregates the total revenue collected, categorized by the type of vehicle (BIKE, CAR, TRUCK).</p>
<p><em><img width="1680" height="1050" alt="Screenshot 2026-05-19 at 3 55 30 PM" src="https://github.com/user-attachments/assets/c62d0193-4ad8-408b-9d02-e5fd84308906" />
</em></p>

<h3>View Parking Details</h3>
<p>Validates an active parking session and displays real-time data including Floor Number, Spot ID, and Entry Time.</p>
<p><em><img width="1223" height="651" alt="Screenshot 2026-05-19 at 3 55 51 PM" src="https://github.com/user-attachments/assets/cadd2dda-49e3-40f7-b6c1-a6a99e34457f" />
</em></p>

<h3>View Past Bills</h3>
<p>Fetches the complete historical billing records for a specific vehicle.</p>
<p><em><img width="1680" height="1050" alt="Screenshot 2026-05-19 at 3 56 27 PM" src="https://github.com/user-attachments/assets/68113cf0-b836-4ce1-85a1-7fb31cc974fe" />
</em></p>

<hr>

<h2>Database Structure (Tables)</h2>

<img width="1680" height="1050" alt="Screenshot 2026-05-19 at 4 08 38 PM" src="https://github.com/user-attachments/assets/7868d81c-db55-48da-9c2b-1a552493d355" />


<p>The system utilizes a relational database architecture. Below are the primary entities mapped to the database tables:</p>

<h3>vehicles</h3>
<p>Stores registration details including <code>vehicle_number</code> (unique), <code>owner_name</code>, <code>phone_number</code>, <code>vehicle_type</code>, and current <code>is_parked</code> true/false flag.</p>

<h3>parking_floors</h3>
<p>Defines the physical layout. Stores the <code>floor_number</code> and maps one-to-many to the individual parking spots.</p>

<h3>parking_spots</h3>
<p>Represents individual bays. Stores <code>parking_id</code>, <code>row_column_id</code>, <code>slot_type</code> (matches vehicle type), and the real-time <code>status</code> (AVAILABLE or OCCUPIED).</p>

<h3>admin_records</h3>
<p>Logs all parking sessions. Includes foreign keys to the vehicle and parking spot, <code>in_time_stamp</code>, <code>out_time_stamp</code>, the <code>allocation_strategy</code> used, and an <code>active</code> flag.</p>

<h3>bills</h3>
<p>Financial records tied to completed parking sessions. Stores <code>entry_time</code>, <code>exit_time</code>, calculated <code>duration_minutes</code>, and the final monetary <code>amount</code>.</p>

<hr>

<h2>Technical Stack</h2>
<ul>
    <li><strong>Java:</strong> Core programming language.</li>
    <li><strong>Spring Boot:</strong> Application framework (Web, Data JPA).</li>
    <li><strong>Hibernate:</strong> Object-Relational Mapping (ORM).</li>
    <li><strong>PostgreSQL:</strong> Relational Database Management System.</li>
</ul>



SQL requirements
<img width="1680" height="1050" alt="Screenshot 2026-05-19 at 4 11 59 PM" src="https://github.com/user-attachments/assets/b0964d96-4afb-4914-b888-f7f4a4bc8485" />

<img width="1680" height="1050" alt="Screenshot 2026-05-19 at 4 11 40 PM" src="https://github.com/user-attachments/assets/18dadf48-7d45-46af-8e55-e9773a98a58a" />
