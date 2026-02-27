// js/booking.js

document.addEventListener('DOMContentLoaded', () => {
    const currentPage = window.location.pathname;

    // Booking Form Page Logic (booking-form.html)
    if (currentPage.includes('booking-form.html')) {
        if (!isLoggedIn()) { // Assumes isLoggedIn is globally available or in auth.js
            alert("Please login to book a session.");
            window.location.href = '/login.html';
            return;
        }

        const tutorId = getQueryParam('id') || getQueryParam('tutorId');
        const bookingForm = document.getElementById('bookingForm');
        const tutorNameDisplay = document.getElementById('tutorNameDisplay');
        const subjectSelect = document.getElementById('subject'); // Get the new select element
        const errorMessageDiv = document.getElementById('errorMessage');

        if (!tutorId) {
            if (errorMessageDiv) errorMessageDiv.textContent = 'Tutor ID not provided.';
            if (bookingForm) bookingForm.style.display = 'none';
            return;
        }

        // Fetch tutor details to display name and populate subjects dropdown
        fetchData(`/tutors/${tutorId}`)
            .then(tutor => {
                if (tutorNameDisplay) tutorNameDisplay.textContent = tutor.name;

                // Populate subject dropdown
                if (subjectSelect && tutor.subjects && tutor.subjects.length > 0) {
                    subjectSelect.innerHTML = '<option value="">-- Select a Subject --</option>'; // Clear loading/default
                    tutor.subjects.forEach(subject => {
                        const option = document.createElement('option');
                        option.value = subject;
                        option.textContent = subject;
                        subjectSelect.appendChild(option);
                    });
                } else if (subjectSelect) {
                    subjectSelect.innerHTML = '<option value="">No subjects listed for this tutor</option>';
                    subjectSelect.disabled = true;
                }
            })
            .catch(error => {
                if (tutorNameDisplay) tutorNameDisplay.textContent = 'Unknown Tutor';
                if (subjectSelect) subjectSelect.innerHTML = '<option value="">Error loading subjects</option>';
                if (errorMessageDiv) errorMessageDiv.textContent = 'Could not load tutor details.';
                console.error("Error fetching tutor details for booking form:", error);
            });

        if (bookingForm) {
            bookingForm.addEventListener('submit', async (event) => {
                event.preventDefault();
                const formData = new FormData(bookingForm);
                const userSession = getUserSession(); // from auth.js

                if (!userSession) {
                    alert("Session expired. Please login again.");
                    window.location.href = '/login.html';
                    return;
                }

                const bookingData = {
                    studentId: userSession.userId,
                    tutorId: tutorId,
                    sessionDateTime: formData.get('sessionDateTime'),
                    subject: formData.get('subject'), // This will now get the value from the select dropdown
                    notes: formData.get('notes') || "" // Include notes if provided
                };

                if (!bookingData.subject) { // Check if a subject was selected
                    if(errorMessageDiv) errorMessageDiv.textContent = "Please select a subject.";
                    return;
                }
                if (!bookingData.sessionDateTime) {
                    if(errorMessageDiv) errorMessageDiv.textContent = "Date and Time are required.";
                    return;
                }

                try {
                    const createdBooking = await fetchData('/bookings', {
                        method: 'POST',
                        headers: { 'Content-Type': 'application/json' },
                        body: JSON.stringify(bookingData)
                    });
                    window.location.href = `/booking-confirmation.html?bookingId=${createdBooking.bookingId}`;
                } catch (error) {
                    if (errorMessageDiv) errorMessageDiv.textContent = error.message || 'Booking failed. Please try again.';
                    console.error("Booking error:", error);
                }
            });
        }
    }

    // Booking Confirmation Page Logic (booking-confirmation.html)
    if (currentPage.includes('booking-confirmation.html')) {
        const bookingId = getQueryParam('bookingId');
        const confirmationDetailsDiv = document.getElementById('confirmationDetails');

        if (!bookingId) {
            if (confirmationDetailsDiv) confirmationDetailsDiv.innerHTML = '<p class="text-red-400">Booking ID not provided.</p>';
            return;
        }

        fetchData(`/bookings/${bookingId}`)
            .then(async booking => {
                if (confirmationDetailsDiv) {
                    let tutorName = 'N/A';
                    let studentName = 'N/A';
                    try {
                        const tutor = await fetchData(`/tutors/${booking.tutorId}`);
                        tutorName = tutor.name;
                    } catch (e) { console.error("Failed to fetch tutor name for confirmation"); }
                    try {
                        // Assuming studentId in booking corresponds to a userId in users.txt
                        const studentUser = await fetchData(`/users/${booking.studentId}`);
                        studentName = studentUser.username;
                    } catch (e) { console.error("Failed to fetch student name for confirmation"); }

                    confirmationDetailsDiv.innerHTML = `
                        <h2 class="text-2xl font-semibold text-green-400 mb-4">Booking Confirmed!</h2>
                        <p><strong class="text-gray-300">Booking ID:</strong> ${booking.bookingId}</p>
                        <p><strong class="text-gray-300">Tutor:</strong> ${tutorName}</p>
                        <p><strong class="text-gray-300">Student:</strong> ${studentName}</p>
                        <p><strong class="text-gray-300">Date & Time:</strong> ${new Date(booking.sessionDateTime).toLocaleString()}</p>
                        <p><strong class="text-gray-300">Subject:</strong> ${booking.subject}</p>
                        <p><strong class="text-gray-300">Status:</strong> ${booking.status}</p>
                        ${booking.notes ? `<p><strong class="text-gray-300">Notes:</strong> ${booking.notes}</p>` : ''}
                        <div class="mt-6">
                            <a href="/payment-checkout.html?bookingId=${booking.bookingId}" class="btn-primary">Proceed to Payment</a>
                            <a href="/my-bookings.html" class="btn-secondary ml-2">My Bookings</a>
                        </div>
                    `;
                }
            })
            .catch(error => {
                if (confirmationDetailsDiv) confirmationDetailsDiv.innerHTML = `<p class="text-red-400">Could not load booking details. ${error.message}</p>`;
            });
    }
});
