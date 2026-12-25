<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Biblio-Space | Staff Dashboard</title>
  <link rel="stylesheet" href="assets/css/style.css" />
  <style>
    .top-meta {
      display: flex;
      align-items: center;
      gap: 0.75rem;
      flex-wrap: wrap;
    }

    .summary-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
      gap: 1rem;
      margin-bottom: 1.5rem;
    }

    .stat-card {
      background: #ffffff;
      border: 1px solid #e5e7eb;
      border-radius: 12px;
      padding: 1.15rem 1.35rem;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
    }

    .stat-label {
      font-size: 0.8rem;
      font-weight: 600;
      color: #6b7280;
      text-transform: uppercase;
      letter-spacing: 0.4px;
      margin-bottom: 0.35rem;
    }

    .stat-value {
      font-size: 1.5rem;
      font-weight: 800;
      color: #1e1b4b;
    }

    .filter-bar {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
      gap: 1rem;
      align-items: end;
      margin-bottom: 1.25rem;
      padding-bottom: 1.15rem;
      border-bottom: 1px solid #e5e7eb;
    }

    .action-group {
      display: flex;
      gap: 0.45rem;
      flex-wrap: wrap;
    }

    .btn-sm {
      padding: 0.4rem 0.75rem;
      font-size: 0.82rem;
    }

    .status-unavailable {
      background: #fee2e2;
      color: #991b1b;
    }

    /* Edit Booking Modal */
    .modal-backdrop {
      display: none;
      position: fixed;
      inset: 0;
      background: rgba(17, 24, 39, 0.55);
      z-index: 100;
      align-items: center;
      justify-content: center;
      padding: 1rem;
    }

    .modal-backdrop.open {
      display: flex;
    }

    .modal-box {
      background: #ffffff;
      border-radius: 12px;
      border: 1px solid #e5e7eb;
      width: 100%;
      max-width: 540px;
      padding: 1.5rem;
      box-shadow: 0 20px 45px rgba(0, 0, 0, 0.25);
    }

    .modal-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 1rem;
      padding-bottom: 0.75rem;
      border-bottom: 1px solid #e5e7eb;
    }

    .modal-header h3 {
      color: #1e1b4b;
      font-size: 1.15rem;
    }

    .modal-footer {
      display: flex;
      justify-content: flex-end;
      gap: 0.75rem;
      margin-top: 1.25rem;
    }
  </style>
</head>
<body>

  <nav class="navbar">
    <div class="navbar-brand">
      <span>Biblio-Space</span>
      <span class="badge-gold">Staff Portal</span>
    </div>
    <div class="nav-links">
      <a href="staff-dashboard" class="active">Dashboard</a>
      <a href="staff-schedule">Monthly Schedule</a>
      <a href="logout" class="btn-logout">Logout</a>
    </div>
  </nav>

  <div class="container">
<c:if test="${not empty message}"><div class="alert ${ok ? 'alert-success' : 'alert-danger'}" style="display:block">${fn:escapeXml(message)}</div></c:if>
  <style>
    .d-grid{display:grid;gap:1rem;grid-template-columns:repeat(auto-fit,minmax(200px,1fr));margin-bottom:1rem}
    .d-wide{display:grid;gap:1rem;grid-template-columns:repeat(auto-fit,minmax(320px,1fr));margin-bottom:1rem}
    .d-wide>.card,.d-grid>.card{margin:0}
    .d-stat{display:flex;align-items:center;gap:1rem;color:#fff;border-radius:14px;padding:1.25rem}
    .d-icon{font-size:1.6rem;width:52px;height:52px;border-radius:12px;background:rgba(255,255,255,.2);display:flex;align-items:center;justify-content:center}
    .d-num{font-size:2rem;font-weight:700;line-height:1.1}
    .d-cols{display:flex;align-items:flex-end;gap:.75rem;height:200px;overflow-x:auto}
    .d-col{flex:1;min-width:52px;height:100%;display:flex;flex-direction:column;justify-content:flex-end;align-items:center;font-size:.8rem}
    .d-bar{width:100%;max-width:56px;background:linear-gradient(#6366f1,#3730a3);border-radius:8px 8px 0 0}
    .d-donut{width:170px;height:170px;margin:0 auto;border-radius:50%;display:flex;align-items:center;justify-content:center}
    .d-hole{width:118px;height:118px;border-radius:50%;background:#fff;display:flex;flex-direction:column;align-items:center;justify-content:center}
    .d-row{display:grid;grid-template-columns:minmax(120px,35%) 1fr 2rem;gap:.75rem;align-items:center;margin-bottom:.75rem;font-size:.9rem}
  </style>
  <h1 style="margin-bottom:1rem">Staff Dashboard</h1>
  <div class="d-grid">
    <div class="d-stat" style="background:#4338ca"><div class="d-icon" aria-hidden="true">&#128203;</div><div><div class="d-num">${total}</div><div>Total bookings</div></div></div>
    <div class="d-stat" style="background:#047857"><div class="d-icon" aria-hidden="true">&#10004;</div><div><div class="d-num">${confirmed}</div><div>Confirmed</div></div></div>
    <div class="d-stat" style="background:#b91c1c"><div class="d-icon" aria-hidden="true">&#10006;</div><div><div class="d-num">${cancelled}</div><div>Cancelled</div></div></div>
    <div class="d-stat" style="background:#b45309"><div class="d-icon" aria-hidden="true">&#128682;</div><div><div class="d-num">${available}</div><div>Rooms available</div></div></div>
  </div>
  <div class="d-wide">
    <div class="card">
      <div class="card-title">Confirmed bookings by month</div>
      <c:if test="${confirmed == 0}"><p>No confirmed bookings yet.</p></c:if>
      <div class="d-cols">
        <c:forEach var="e" items="${perMonth}">
          <div class="d-col"><strong>${e.value}</strong><div class="d-bar" style="height:${e.value * 80 / monthMax}%"></div><span>${e.key}</span></div>
        </c:forEach>
      </div>
    </div>
    <div class="card">
      <div class="card-title">Booking status</div>
      <div class="d-donut" style="background:#e5e7eb;<c:if test='${total > 0}'>background:conic-gradient(#4338ca 0 ${percent}%, #ef4444 0)</c:if>">
        <div class="d-hole"><span class="d-num">${percent}%</span><span>confirmed</span></div>
      </div>
      <p style="text-align:center"><span style="color:#4338ca">&#9632;</span> Confirmed ${confirmed} &nbsp; <span style="color:#ef4444">&#9632;</span> Cancelled ${cancelled}</p>
    </div>
  </div>
  <div class="card">
    <div class="card-title">Most booked rooms</div>
    <c:forEach var="e" items="${perRoom}">
      <div class="d-row"><span>${fn:escapeXml(e.key)}</span><div class="progress-track"><div class="progress-fill" style="width:${e.value * 100 / roomMax}%"></div></div><strong>${e.value}</strong></div>
    </c:forEach>
  </div>
<div class="card" style="overflow-x:auto"><div class="card-title">All bookings</div>
<table style="width:100%;text-align:left"><tr><th>Booking</th><th>Student</th><th>Room</th><th>Date</th><th>Time</th><th>Status</th><th>Action</th></tr>
<c:forEach var="b" items="${bookings}"><tr><td>${b.bookingID}</td><td>${b.studID}</td><td>${fn:escapeXml(b.roomName)}</td><td>${b.bookDate}</td><td>${b.startTime} - ${b.endTime}</td><td>${b.status}</td><td><c:if test="${b.upcoming and b.status == 'Confirmed'}"><details><summary>Edit</summary><form method="post" onsubmit="return confirm('Are you sure you want to change this booking?')" style="margin:0.25rem 0"><input type="hidden" name="action" value="edit"><input type="hidden" name="bookingID" value="${b.bookingID}"><select name="roomID"><c:forEach var="room" items="${rooms}"><option value="${room.roomID}" ${room.roomID == b.roomID ? "selected" : ""}>${room.roomID}</option></c:forEach></select> <input type="date" name="date" value="${b.bookDate}" min="${today}" required> <select name="start"><option value="8">8:00</option><option value="9">9:00</option><option value="10">10:00</option><option value="11">11:00</option><option value="12">12:00</option><option value="13">13:00</option><option value="14">14:00</option><option value="15">15:00</option><option value="16">16:00</option><option value="17">17:00</option></select> <select name="hours"><option value="1">1 hour(s)</option><option value="2">2 hour(s)</option><option value="3">3 hour(s)</option></select> <button class="btn btn-primary">Save</button></form></details></c:if><form method="post" onsubmit="return confirm('Are you sure you want to delete this booking?')" style="margin:0.25rem 0"><input type="hidden" name="action" value="delete"><input type="hidden" name="bookingID" value="${b.bookingID}"><button class="btn btn-outline">Delete</button></form></td></tr></c:forEach>
</table></div>
<div class="card"><div class="card-title">Rooms</div>
<c:forEach var="room" items="${rooms}"><p>${room.roomID} ${fn:escapeXml(room.roomName)}: <strong>${room.status}</strong></p><form method="post" onsubmit="return confirm('Are you sure? Putting a room under maintenance cancels its upcoming bookings.')" style="margin:0.25rem 0"><input type="hidden" name="action" value="room"><input type="hidden" name="roomID" value="${room.roomID}"><select name="status"><option>Available</option><option>Under Maintenance</option></select> <button class="btn btn-outline">Update status</button></form></c:forEach></div>
</div>
</body>
</html>
