CREATE TABLE notification_templates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_type VARCHAR(255) NOT NULL,
    notification_type VARCHAR(50) NOT NULL,
    subject_template VARCHAR(255),
    body_template TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_event_notification (event_type, notification_type)
);

-- Insert templates for USER_CREATED
INSERT INTO notification_templates (event_type, notification_type, subject_template, body_template) VALUES
('USER_CREATED', 'EMAIL', 'Welcome to our platform ${customerName}!', 'Dear ${customerName},\n\nWe are thrilled to welcome you to our platform.\nYour account is now active.\n\nBest Regards,\nThe Team'),
('USER_CREATED', 'SMS', NULL, 'Hi ${customerName}, welcome to our app! We are glad to have you.'),
('USER_CREATED', 'WHATSAPP', NULL, '🎉 *Welcome!*\n\nHi ${customerName},\nWelcome to the platform. We are excited to have you on board!');

-- Insert templates for ORDER_PLACED
INSERT INTO notification_templates (event_type, notification_type, subject_template, body_template) VALUES
('ORDER_PLACED', 'EMAIL', 'Order Confirmation - #${orderId}', 'Dear ${customerName},\n\nYour order #${orderId} has been successfully placed.\nIt will be shipped shortly.\n\nThank you!'),
('ORDER_PLACED', 'SMS', NULL, 'Hi ${customerName}, your order #${orderId} is confirmed.'),
('ORDER_PLACED', 'WHATSAPP', NULL, '🛍️ *Order Confirmed*\n\nHi ${customerName},\nYour order *#${orderId}* has been successfully placed.');
