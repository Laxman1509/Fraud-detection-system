INSERT INTO audit_logs (
    transaction_id,
    user_id,
    amount,
    location,
    channel,
    device_id,
    score,
    decision,
    triggered_rules,
    alert_raised,
    created_at
) VALUES
    (
        'TXN-DEMO-1001',
        'USER-ALPHA',
        62000,
        'USA',
        'web',
        'temp123',
        90,
        'BLOCK',
        'Transaction amount is above the safe threshold, Transaction originated outside the primary operating region',
        TRUE,
        NOW() - INTERVAL '3 minute'
    ),
    (
        'TXN-DEMO-1002',
        'USER-BETA',
        25000,
        'India',
        'mobile',
        'android-11',
        55,
        'STEP_UP',
        'User transaction velocity is above the configured threshold',
        TRUE,
        NOW() - INTERVAL '2 minute'
    ),
    (
        'TXN-DEMO-1003',
        'USER-GAMMA',
        4500,
        'India',
        'web',
        'trusted-device-1',
        12,
        'ALLOW',
        '',
        FALSE,
        NOW() - INTERVAL '1 minute'
    )
ON CONFLICT (transaction_id) DO NOTHING;
