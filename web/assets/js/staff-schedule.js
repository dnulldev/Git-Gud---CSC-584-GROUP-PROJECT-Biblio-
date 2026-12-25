const pageData = document.getElementById('bookingData').dataset;

    const DEFAULT_BOOKINGS = [
      {
        bookId: 'BK-1001',
        studId: '20261001',
        roomId: 'R01',
        roomName: 'Discussion Room A (Level 2)',
        bookDate: pageData.today,
        startTime: '09:00',
        endTime: '11:00',
        hours: 2,
        status: 'Confirmed'
      },
      {
        bookId: 'BK-1002',
        studId: '20261004',
        roomId: 'R03',
        roomName: 'Presentation Lab 1 (Level 3)',
        bookDate: pageData.today,
        startTime: '14:00',
        endTime: '16:00',
        hours: 2,
        status: 'Confirmed'
      },
      {
        bookId: 'BK-1003',
        studId: '20261008',
        roomId: 'R02',
        roomName: 'Discussion Room B (Level 2)',
        bookDate: '2026-11-23',
        startTime: '10:00',
        endTime: '12:00',
        hours: 2,
        status: 'Confirmed'
      },
      {
        bookId: 'BK-1004',
        studId: '20261012',
        roomId: 'R01',
        roomName: 'Discussion Room A (Level 2)',
        bookDate: '2026-11-25',
        startTime: '13:00',
        endTime: '15:00',
        hours: 2,
        status: 'Cancelled'
      },
      {
        bookId: 'BK-1005',
        studId: '20261015',
        roomId: 'R03',
        roomName: 'Presentation Lab 1 (Level 3)',
        bookDate: '2026-11-27',
        startTime: '08:00',
        endTime: '10:00',
        hours: 2,
        status: 'Confirmed'
      }
    ];

    const WEEKDAYS = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];
    let selectedDate = pageData.today;

    const sessionUser = JSON.parse(sessionStorage.getItem('biblio_user'));
    const staffId = (sessionUser && sessionUser.role === 'staff' && sessionUser.userId) ? sessionUser.userId : pageData.staffId;
    document.getElementById('staffBadge').textContent = `StaffID: ${staffId} • View Only`;

    function getBookings() {
      return JSON.parse(document.getElementById('bookingData').textContent);
    }

    function changeMonth(delta) {
      const input = document.getElementById('scheduleMonth');
      const [yearStr, monthStr] = input.value.split('-');
      const d = new Date(Number(yearStr), Number(monthStr) - 1 + delta, 1);
      const nextVal = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`;
      input.value = nextVal;
      selectedDate = `${nextVal}-01`;
      renderSchedule();
    }

    function selectDay(dateStr) {
      selectedDate = dateStr;
      renderSchedule();
    }

    function renderSchedule() {
      const monthVal = document.getElementById('scheduleMonth').value || '2026-11';
      const roomFilter = document.getElementById('roomFilter').value;
      const [year, month] = monthVal.split('-').map(Number);

      if (!selectedDate.startsWith(monthVal)) {
        selectedDate = `${monthVal}-01`;
      }

      const allBookings = getBookings().filter(b => {
        const matchMonth = b.bookDate && b.bookDate.startsWith(monthVal);
        const matchRoom = roomFilter === 'ALL' || b.roomId === roomFilter;
        return matchMonth && matchRoom;
      });

      document.getElementById('monthlyTotalBadge').textContent =
        `${allBookings.length} Booking(s) in ${monthVal}`;

      const firstDayIndex = new Date(year, month - 1, 1).getDay();
      const daysInMonth = new Date(year, month, 0).getDate();

      let html = WEEKDAYS.map(day => `<div class="cal-weekday">${day}</div>`).join('');

      for (let i = 0; i < firstDayIndex; i++) {
        html += `<div class="cal-cell empty"></div>`;
      }

      for (let day = 1; day <= daysInMonth; day++) {
        const dateStr = `${monthVal}-${String(day).padStart(2, '0')}`;
        const dayBookings = allBookings
          .filter(b => b.bookDate === dateStr)
          .sort((a, b) => (a.startTime || '').localeCompare(b.startTime || ''));

        const isSelected = dateStr === selectedDate;
        const chipsHtml = dayBookings.map(b => `
          <div class="booking-chip ${b.status === 'Cancelled' ? 'cancelled' : ''}">
            <span class="chip-time">${b.startTime} - ${b.endTime}</span>
            <span class="chip-meta">${b.roomId} &bull; ${b.studId}</span>
          </div>
        `).join('');

        html += `
          <div class="cal-cell ${isSelected ? 'selected-day' : ''}" onclick="selectDay('${dateStr}')">
            <div class="cal-day-header">
              <span class="cal-day-num">${day}</span>
              ${dayBookings.length > 0 ? `<span class="cal-count-pill">${dayBookings.length}</span>` : ''}
            </div>
            ${chipsHtml}
          </div>
        `;
      }

      document.getElementById('calendarGrid').innerHTML = html;
      renderDayDetail(selectedDate, allBookings);
    }

    function renderDayDetail(dateStr, monthBookings) {
      document.getElementById('dayDetailTitle').textContent = `Day Schedule Breakdown (${dateStr})`;
      const dayItems = monthBookings
        .filter(b => b.bookDate === dateStr)
        .sort((a, b) => (a.startTime || '').localeCompare(b.startTime || ''));

      const tbody = document.getElementById('dayDetailBody');
      if (dayItems.length === 0) {
        tbody.innerHTML = `<tr><td colspan="7" style="text-align:center; color:#6b7280;">No room reservations scheduled on ${dateStr}.</td></tr>`;
        return;
      }

      tbody.innerHTML = dayItems.map(b => {
        const isConfirmed = b.status === 'Confirmed';
        return `
          <tr>
            <td><strong>${b.bookDate}</strong></td>
            <td>${b.startTime} - ${b.endTime}</td>
            <td><strong>${b.roomId}</strong></td>
            <td>${b.roomName || '-'}</td>
            <td>${b.studId}</td>
            <td>${b.bookId}</td>
            <td>
              <span class="status-pill ${isConfirmed ? 'status-confirmed' : 'status-cancelled'}">
                ${b.status}
              </span>
            </td>
          </tr>
        `;
      }).join('');
    }

    document.getElementById('scheduleMonth').addEventListener('change', renderSchedule);
    document.getElementById('roomFilter').addEventListener('change', renderSchedule);

    renderSchedule();