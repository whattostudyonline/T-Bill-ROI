<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>T-Bill Return Calculator | MoneyBank</title>
    <!-- Fonts -->
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Outfit:wght@300;400;500;600;700&display=swap" rel="stylesheet">
    <!-- Bootstrap 5.3 -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <!-- Icons -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">

    <style>
        :root {
            --primary-gradient: linear-gradient(135deg, #6366f1 0%, #a855f7 100%);
            --surface-color: #ffffff;
            --bg-color: #f8fafc;
            --text-main: #1e293b;
            --text-secondary: #64748b;
            --accent-color: #6366f1;
        }

        body {
            font-family: 'Outfit', sans-serif;
            background-color: var(--bg-color);
            color: var(--text-main);
            min-height: 100vh;
            display: flex;
            flex-direction: column;
        }

        .main-container {
            flex: 1;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 2rem 1rem;
        }

        .calculator-card {
            background: rgba(255, 255, 255, 0.95);
            backdrop-filter: blur(20px);
            border-radius: 24px;
            box-shadow: 0 20px 40px -12px rgba(0, 0, 0, 0.1);
            border: 1px solid rgba(255, 255, 255, 0.5);
            overflow: hidden;
            width: 100%;
            max-width: 500px;
            transition: transform 0.3s ease;
        }

        .calculator-card:hover {
            transform: translateY(-5px);
            box-shadow: 0 25px 50px -12px rgba(99, 102, 241, 0.15);
        }

        .card-header-custom {
            background: var(--primary-gradient);
            padding: 2rem;
            text-align: center;
            color: white;
            border: none;
        }

        .card-header-custom h1 {
            font-size: 1.75rem;
            font-weight: 700;
            margin-bottom: 0.5rem;
            letter-spacing: -0.5px;
        }

        .card-header-custom p {
            opacity: 0.9;
            margin: 0;
            font-weight: 300;
        }

        .card-body-custom {
            padding: 2rem;
        }

        .form-label {
            font-weight: 500;
            color: var(--text-main);
            margin-bottom: 0.5rem;
            font-size: 0.95rem;
        }

        .input-group-text {
            background-color: #f1f5f9;
            border: 1px solid #e2e8f0;
            color: var(--text-secondary);
        }

        .form-control,
        .form-select {
            border: 1px solid #e2e8f0;
            padding: 0.75rem 1rem;
            font-size: 1rem;
            border-radius: 12px;
            transition: all 0.2s;
        }

        .form-control:focus,
        .form-select:focus {
            border-color: var(--accent-color);
            box-shadow: 0 0 0 4px rgba(99, 102, 241, 0.1);
        }

        .btn-action {
            padding: 1rem;
            font-weight: 600;
            border-radius: 12px;
            font-size: 1.05rem;
            transition: all 0.2s;
        }

        .btn-calculate {
            background: var(--primary-gradient);
            border: none;
            color: white;
            flex: 2;
        }

        .btn-calculate:hover {
            filter: brightness(110%);
        }

        .btn-reset {
            background: white;
            border: 1px solid #e2e8f0;
            color: var(--text-secondary);
            flex: 1;
        }

        .btn-reset:hover {
            background: #f1f5f9;
            color: var(--text-main);
        }

        .result-box {
            background: #f8fafc;
            border-radius: 16px;
            padding: 1.5rem;
            margin-top: 2rem;
            border: 1px solid #e2e8f0;
            display: none;
            /* Hidden by default */
        }

        .result-row {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 1rem;
            padding-bottom: 1rem;
            border-bottom: 1px solid #e2e8f0;
        }

        .result-row:last-child {
            margin-bottom: 0;
            padding-bottom: 0;
            border-bottom: none;
        }

        .result-label {
            color: var(--text-secondary);
            font-size: 0.95rem;
        }

        .result-value {
            font-weight: 700;
            color: var(--text-main);
            font-size: 1.1rem;
        }

        .result-total {
            color: var(--accent-color);
            font-size: 1.5rem;
        }

        .period-selector .btn-check:checked+.btn {
            background-color: var(--accent-color);
            border-color: var(--accent-color);
            color: white;
        }

        .period-selector .btn {
            border-radius: 10px;
            margin: 0 2px;
            font-weight: 500;
        }

        footer {
            text-align: center;
            padding: 1rem;
            color: var(--text-secondary);
            font-size: 0.85rem;
        }
    </style>
</head>

<body>

    <div class="main-container">
        <div class="calculator-card">
            <div class="card-header-custom">
                <h1><i class="bi bi-bank2 me-2"></i>T-Bill ROI Calculator</h1>
                <p>Calculate your specific Return on Investment</p>
            </div>

            <div class="card-body-custom">
                <form id="roiForm">
                    <!-- Investment Amount -->
                    <div class="mb-4">
                        <label for="investmentAmount" class="form-label">Investment Amount (₹)</label>
                        <div class="input-group">
                            <span class="input-group-text">₹</span>
                            <input type="number" class="form-control" id="investmentAmount" placeholder="e.g. 100000"
                                required min="1000">
                        </div>
                    </div>

                    <!-- Tenure Selection -->
                    <div class="mb-4">
                        <label class="form-label d-block">Maturity Period</label>
                        <div class="btn-group w-100 period-selector" role="group">
                            <input type="radio" class="btn-check" name="period" id="days91" value="91" checked>
                            <label class="btn btn-outline-secondary" for="days91">91 Days</label>

                            <input type="radio" class="btn-check" name="period" id="days182" value="182">
                            <label class="btn btn-outline-secondary" for="days182">182 Days</label>

                            <input type="radio" class="btn-check" name="period" id="days364" value="364">
                            <label class="btn btn-outline-secondary" for="days364">364 Days</label>
                        </div>
                    </div>

                    <!-- Yield Input -->
                    <div class="mb-4">
                        <label for="yieldRate" class="form-label">T-Bill Yield (%)</label>
                        <div class="input-group">
                            <input type="number" class="form-control" id="yieldRate" placeholder="e.g. 5.19" step="0.01"
                                required>
                            <span class="input-group-text">%</span>
                        </div>
                        <div class="form-text">Enter the annualized yield rate for the T-Bill.</div>
                    </div>

                    <div class="d-flex gap-3 mt-4">
                        <button type="button" class="btn btn-action btn-reset" id="btnReset">
                            <i class="bi bi-arrow-counterclockwise me-1"></i> Reset
                        </button>
                        <button type="submit" class="btn btn-action btn-calculate">
                            Calculate
                        </button>
                    </div>
                </form>

                <!-- Results Section -->
                <div id="results" class="result-box">
                    <div class="result-row">
                        <span class="result-label">Investment Amount</span>
                        <span class="result-value" id="resInvestment">₹0</span>
                    </div>
                    <div class="result-row">
                        <span class="result-label">Tenure</span>
                        <span class="result-value" id="resTenure">0 Days</span>
                    </div>
                    <div class="result-row">
                        <span class="result-label">Rate of Return</span>
                        <span class="result-value text-success" id="resRate">0%</span>
                    </div>
                    <div class="result-row">
                        <span class="result-label">Interest Earned</span>
                        <span class="result-value text-success" id="resInterest">₹0</span>
                    </div>
                    <div class="result-row pt-3 border-top">
                        <span class="result-label">Total Maturity Value</span>
                        <span class="result-value result-total" id="resTotal">₹0</span>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <footer>
        <p>&copy; 2024 MoneyBank. All rights reserved.</p>
    </footer>

    <!-- jQuery 3.7.1 -->
    <script src="https://code.jquery.com/jquery-3.7.1.min.js"></script>
    <!-- Bootstrap Bundle -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>

    <script>
        $(document).ready(function () {
            // Currency formatter
            const formatCurrency = (amount) => {
                return new Intl.NumberFormat('en-IN', {
                    style: 'currency',
                    currency: 'INR',
                    maximumFractionDigits: 0
                }).format(amount);
            };

            // Calculate Handler
            $('#roiForm').on('submit', function (e) {
                e.preventDefault();

                // Get values
                const amount = parseFloat($('#investmentAmount').val());
                const days = parseInt($('input[name="period"]:checked').val());
                const yieldRate = parseFloat($('#yieldRate').val());

                if (isNaN(amount) || isNaN(days) || isNaN(yieldRate)) {
                    alert('Please fill in all fields correctly.');
                    return;
                }

                // Calculation
                // Standard T-Bill Calculation: 
                // Interest = Principal * (Yield / 100) * (Days / 365)
                const interest = amount * (yieldRate / 100) * (days / 365);
                const totalMaturity = amount + interest;

                // Update UI with animation
                $('#results').hide().fadeIn(400);

                // Animate Numbers
                $('#resInvestment').text(formatCurrency(amount));
                $('#resTenure').text(days + ' Days');
                $('#resRate').text(yieldRate + '%');

                $('#resInterest').text(formatCurrency(interest));
                $('#resTotal').text(formatCurrency(totalMaturity));

                // Scroll to results on mobile
                if (window.innerWidth < 768) {
                    $('html, body').animate({
                        scrollTop: $("#results").offset().top - 20
                    }, 500);
                }
            });

            // Reset Handler
            $('#btnReset').on('click', function () {
                // Clear Form
                $('#roiForm')[0].reset();
                $('#days91').prop('checked', true); // Reset radio to default

                // Hide Results with animation
                $('#results').fadeOut(300);

                // Optional: Focus back on first input
                $('#investmentAmount').focus();
            });
        });
    </script>
</body>

</html>