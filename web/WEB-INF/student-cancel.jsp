<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Biblio-Space | My Bookings &amp; Cancel</title>
  <link rel="stylesheet" href="assets/css/style.css" />
</head>
<body>

  <nav class="navbar">
    <div class="navbar-brand">
      <span>Biblio-Space</span>
    </div>
    <div class="nav-links">
      <a href="student-book">Book a Room</a>
      <a href="student-cancel" class="active">My Bookings &amp; Cancel</a>
      <a href="logout" class="btn-logout">Logout</a>
    </div>
  </nav>

  <div class="container">
<c:if test="${not empty message}"><div class="alert ${ok ? 'alert-success' : 'alert-danger'}" style="display:block">${fn:escapeXml(message)}</div></c:if>
<div class="card" style="overflow-x:auto"><div class="card-title">My bookings</div>
<table style="width:100%;text-align:left"><tr><th>Booking</th><th>Room</th><th>Date</th><th>Time</th><th>Status</th><th>Action</th></tr>
<c:forEach var="b" items="${bookings}"><tr><td>${b.bookingID}</td><td>${fn:escapeXml(b.roomName)}</td><td>${b.bookDate}</td><td>${b.startTime} - ${b.endTime}</td><td>${b.status}</td><td><c:if test="${b.upcoming and b.status == 'Confirmed'}"><form method="post" onsubmit="return confirm('Are you sure you want to cancel this booking?')" style="margin:0.25rem 0"><input type="hidden" name="action" value="cancel"><input type="hidden" name="bookingID" value="${b.bookingID}"><button class="btn btn-outline">Cancel booking</button></form></c:if></td></tr></c:forEach>
</table></div>
</div>
</body>
</html>
