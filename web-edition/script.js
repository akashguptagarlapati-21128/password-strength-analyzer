document.addEventListener('DOMContentLoaded', () => {
    const passwordInput = document.getElementById('passwordInput');
    const toggleBtn = document.getElementById('toggleVisibility');
    const strengthBar = document.getElementById('strengthBar');
    const strengthLabelSpan = document.querySelector('#strengthLabel span');
    const feedbackList = document.getElementById('feedbackList');

    // Toggle Password Visibility
    toggleBtn.addEventListener('click', () => {
        const type = passwordInput.getAttribute('type') === 'password' ? 'text' : 'password';
        passwordInput.setAttribute('type', type);
        
        // Update SVG icon based on state
        if (type === 'text') {
            toggleBtn.innerHTML = '<svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M9.88 9.88a3 3 0 1 0 4.24 4.24"/><path d="M10.73 5.08A10.43 10.43 0 0 1 12 5c7 0 10 7 10 7a13.16 13.16 0 0 1-1.67 2.68"/><path d="M6.61 6.61A13.526 13.526 0 0 0 2 12s3 7 10 7a9.74 9.74 0 0 0 5.39-1.61"/><line x1="2" y1="2" x2="22" y2="22"/></svg>';
        } else {
            toggleBtn.innerHTML = '<svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="eye-icon"><path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7Z"/><circle cx="12" cy="12" r="3"/></svg>';
        }
    });

    // Analyze Password
    passwordInput.addEventListener('input', (e) => {
        const password = e.target.value;
        const result = analyzePassword(password);
        updateUI(result);
    });

    function analyzePassword(password) {
        if (!password) {
            return {
                level: 0,
                label: 'None',
                color: 'transparent',
                feedback: [{ text: 'Start typing to see feedback...', type: 'placeholder' }]
            };
        }

        let score = 0;
        const feedback = [];

        // Criteria 1: Length
        if (password.length >= 8) {
            score++;
        } else {
            feedback.push({ text: 'Use at least 8 characters.', type: 'warning' });
        }

        // Criteria 2: Uppercase
        if (/[A-Z]/.test(password)) {
            score++;
        } else {
            feedback.push({ text: 'Add at least one uppercase letter.', type: 'warning' });
        }

        // Criteria 3: Lowercase
        if (/[a-z]/.test(password)) {
            score++;
        } else {
            feedback.push({ text: 'Add at least one lowercase letter.', type: 'warning' });
        }

        // Criteria 4: Numbers
        if (/\d/.test(password)) {
            score++;
        } else {
            feedback.push({ text: 'Include at least one number.', type: 'warning' });
        }

        // Criteria 5: Special Characters
        if (/[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]/.test(password)) {
            score++;
        } else {
            feedback.push({ text: 'Include at least one special character.', type: 'warning' });
        }

        // Determine Strength Level
        let level = 0;
        let label = 'None';
        let color = 'transparent';

        if (score <= 2) {
            level = 33;
            label = 'Weak';
            color = 'var(--weak)';
        } else if (score <= 4) {
            level = 66;
            label = 'Medium';
            color = 'var(--medium)';
        } else {
            level = 100;
            label = 'Strong';
            color = 'var(--strong)';
            feedback.push({ text: 'Great job! This is a strong password.', type: 'success' });
        }

        return { level, label, color, feedback };
    }

    function updateUI(result) {
        // Update Bar
        strengthBar.style.width = `${result.level}%`;
        strengthBar.style.backgroundColor = result.color;

        // Update Label
        strengthLabelSpan.textContent = result.label;
        strengthLabelSpan.style.color = result.color === 'transparent' ? 'var(--text-secondary)' : result.color;

        // Update Feedback List
        feedbackList.innerHTML = '';
        result.feedback.forEach(item => {
            const li = document.createElement('li');
            li.className = `feedback-item ${item.type}`;
            li.textContent = item.text;
            feedbackList.appendChild(li);
        });
    }
});
