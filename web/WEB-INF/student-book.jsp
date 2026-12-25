<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Biblio-Space | Book Discussion Room</title>
  <link rel="stylesheet" href="assets/css/style.css" />
</head>
<body>

  <nav class="navbar">
    <div class="navbar-brand">
      <span>Biblio-Space</span>
    </div>
    <div class="nav-links">
      <a href="student-book" class="active">Book a Room</a>
      <a href="student-cancel">My Bookings &amp; Cancel</a>
      <a href="logout" class="btn-logout">Logout</a>
    </div>
  </nav>

  <div class="container">
  <div class="card">
    <h2 style="margin:0">Welcome, ${fn:escapeXml(sessionScope.user.name)}!</h2>
    <p style="margin:0.25rem 0 0;color:#6b7280">Which room would you like to book?</p>
  </div>
  <div class="quota-box">
    <div class="quota-header"><span>Your hours, ${weekStart} to ${weekEnd}</span><span>${used} of 6 used</span></div>
    <div class="progress-track"><div class="progress-fill" style="width:${used * 100 / 6}%"></div></div>
  </div>
  <c:if test="${not empty message}"><div class="alert ${ok ? 'alert-success' : 'alert-danger'}" style="display:block">${fn:escapeXml(message)}</div></c:if>

  <div class="card">
    <div class="card-title"><span>1. Choose when</span><span style="font-size:0.85rem;color:#6b7280">Student ID: ${fn:escapeXml(userId)}</span></div>
    <form method="get" action="student-book" class="form-grid">
      <div class="form-group"><label for="date">Date</label>
        <input type="date" id="date" name="date" value="${date}" min="${minDate}" required onchange="this.form.submit()"></div>
      <div class="form-group"><label for="start">Start time</label>
        <select id="start" name="start" onchange="this.form.submit()">
          <c:forEach var="h" begin="${firstHour}" end="17"><option value="${h}" ${h == start ? 'selected' : ''}>${h}:00</option></c:forEach>
        </select></div>
      <div class="form-group"><label for="hours">Duration</label>
        <select id="hours" name="hours" onchange="this.form.submit()">
          <c:forEach var="n" begin="1" end="${maxHours}"><option value="${n}" ${n == hours ? 'selected' : ''}>${n} hour(s)</option></c:forEach>
        </select></div>
    </form>
  </div>

  <div class="card">
    <div class="card-title">2. Choose a room for ${date}, ${from} to ${to}</div>
    <div class="room-grid">
      <c:forEach var="room" items="${rooms}">
        <c:set var="closed" value="${room.status != 'Available'}"/>
        <c:set var="booked" value="false"/>
        <c:forEach var="t" items="${taken}"><c:if test="${t == room.roomID}"><c:set var="booked" value="true"/></c:if></c:forEach>
        <div class="room-card">
          <div>
            <strong>${fn:escapeXml(room.roomName)}</strong>
            <span class="status-pill ${closed or booked ? 'status-maintenance' : 'status-available'}">${closed ? 'Under maintenance' : booked ? 'Booked' : 'Available'}</span>
            <p style="font-size:0.875rem;color:#6b7280">${fn:escapeXml(room.roomType)}, up to ${room.capacity} people</p>
          </div>
          <c:choose>
            <c:when test="${closed}"><button class="btn btn-outline" disabled>Closed for maintenance</button></c:when>
            <c:when test="${booked}"><button class="btn btn-outline" disabled>Taken at this time</button></c:when>
            <c:when test="${hours > left}"><button class="btn btn-outline" disabled>Not enough weekly hours</button></c:when>
            <c:otherwise>
              <form method="post" action="student-book" data-question="Book ${fn:escapeXml(room.roomName)} on ${date}, ${from} to ${to}?" onsubmit="return confirm(this.getAttribute('data-question'))">
                <input type="hidden" name="action" value="book">
                <input type="hidden" name="roomID" value="${room.roomID}">
                <input type="hidden" name="date" value="${date}">
                <input type="hidden" name="start" value="${start}">
                <input type="hidden" name="hours" value="${hours}">
                <button class="btn btn-primary">Reserve room</button>
              </form>
            </c:otherwise>
          </c:choose>
        </div>
      </c:forEach>
    </div>
  </div>
</div>
</body>
</html>
