# Biblio-Space

A library room and lab reservation system built with Java web technology (MVC).
CSC584 group project, class CS2404C, Universiti Teknologi MARA Shah Alam.

## Features

**Students**

* Register, log in and log out
* See which rooms are available for a chosen date and time
* Book a room and cancel upcoming bookings
* Track weekly hours

**Librarians**

* Dashboard with summary cards and charts
* Edit and delete bookings
* Open rooms or close them for maintenance
* Monthly booking calendar

## Booking rules

* Bookings run from 08:00 to 18:00, for 1 to 3 hours
* Past dates and times are not accepted
* A room cannot be booked twice for the same time
* Each student can book up to 6 hours per week (Monday to Sunday)
* Closing a room for maintenance cancels its upcoming bookings

## Built with

|Layer|Technology|
|-|-|
|Model|JavaBeans and DAO classes|
|View|JSP, HTML, CSS, JavaScript|
|Controller|Servlets and an authentication filter|
|Database|Java DB (Apache Derby)|
|Server|GlassFish 4.1.1|
|Tools|NetBeans 8.2, JDK 8|

## Setup

1. Clone the repository:

```
   git clone https://github.com/dnulldev/Git-Gud---CSC-584-GROUP-PROJECT-Biblio-.git
   ```

2. Open the folder in NetBeans (**File > Open Project**).
3. If `derbyclient.jar` is missing, add it under **Libraries** from `glassfish-4.1.1/javadb/lib`.
4. In the **Services** tab, start **Java DB** and create a database:

   * Name: `BiblioSpaceDB`
   * Username: `BSDB`
   * Password: `BSDB`
5. Connect to it, then run `db.sql` followed by `seed.sql`.
6. **Clean and Build**, then **Run**.

## Sample accounts

For local testing only.

|Role|ID|Password|
|-|-|-|
|Student|`20261001`|`student123`|
|Librarian|`STF-01`|`admin123`|

## Project structure

```
src/java/
  controller/   Servlets and AuthFilter
  DAO/          Database access and booking rules
  model/        JavaBeans
  util/         Database connection
web/
  WEB-INF/      Protected JSP pages
  assets/       CSS and JavaScript
  login.jsp
  register.jsp
  index.html
storyboard/     Original HTML prototype
db.sql          Database tables
seed.sql        Sample data
```

## Database tables

`Student`, `Staff`, `Room`, `Booking`, `Timeslot`, `Booking\_Timeslot`

## Team

|Name|Matric ID|
|-|-|
|Muhammad Rahimi bin Syahman|2026124189|
|Muhammad Danial Hakimi|2026138509|
|Irdina Sofiyah binti Jailani|2024238746|
|Muhammad Azri Azizi bin Shahril Nizam|2026118777|

## Known limitations

* Passwords are stored as plain text. A real deployment should hash them.

