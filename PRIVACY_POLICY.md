# Privacy Policy for P2P Binance Supervisor

**Last updated**: January 10, 2026

## Overview

P2P Binance Supervisor ("the App") is committed to protecting your privacy. This Privacy Policy explains how we handle information when you use our application.

## Information Collection and Use

### Data We DO NOT Collect

The App **does not collect, transmit, or share** any personal information. Specifically:

- ❌ No user accounts or registration required
- ❌ No personal identification information
- ❌ No location data
- ❌ No device identifiers
- ❌ No analytics or tracking
- ❌ No advertising identifiers
- ❌ No usage statistics sent to external servers

### Data Stored Locally

All data is stored **exclusively on your device** and never leaves it:

- ✅ Price history from Binance P2P API
- ✅ Custom filter configurations
- ✅ App settings (notification preferences, monitoring intervals)
- ✅ Alert thresholds

This data is stored in:
- Local SQLite database (Room)
- SharedPreferences files
- All stored in app's private directory (`/data/data/com.p2pbinance.supervisor/`)

### Third-Party Services

The App only communicates with:

**Binance P2P Public API** (`https://p2p.binance.com`)
- Purpose: Fetch current USDT/VES exchange rates
- Data sent: None (public read-only API)
- No authentication required
- No user data transmitted

We do not control and are not responsible for Binance's privacy practices. Please review [Binance's Privacy Policy](https://www.binance.com/en/privacy).

## Permissions

The App requests the following Android permissions:

- **INTERNET**: Required to fetch price data from Binance P2P API
- **POST_NOTIFICATIONS**: Required to show price movement alerts
- **VIBRATE**: Optional, for alert vibrations
- **WAKE_LOCK**: Required for background monitoring
- **FOREGROUND_SERVICE**: Required for reliable background operation

No permission is used to collect or transmit personal data.

## Data Security

- All data remains on your device
- No remote servers or databases
- No data transmission to our servers (we don't have any)
- Data is protected by Android's app sandboxing
- Uninstalling the app removes all stored data

## Children's Privacy

The App does not knowingly collect information from children under 13. The App is not directed to children.

## Data Retention

- Data is stored indefinitely on your device
- Automatic cleanup of price history older than 30 days
- You can clear all data by uninstalling the app
- No data is retained on external servers

## Your Rights

Since no data is collected or transmitted, you have complete control:

- All data stays on your device
- Delete the app to remove all data
- No need to request data deletion from us
- No data portability issues (all data is already local)

## Changes to This Policy

We may update this Privacy Policy. Changes will be posted in the app and on our GitHub repository with an updated "Last updated" date.

## Open Source

This app is open source. You can review the code at:
https://github.com/ElvicP/p2pbinsupervisor

## Contact

For questions about this Privacy Policy:
- GitHub Issues: https://github.com/ElvicP/p2pbinsupervisor/issues
- Email: [Your Email Here]

## Compliance

This app complies with:
- Google Play Developer Program Policies
- Android's security and privacy requirements
- No GDPR concerns (no personal data collected)
- No COPPA concerns (not directed to children)

## Summary

**In simple terms**: This app doesn't collect any information about you. Everything stays on your phone. We only fetch public price data from Binance. That's it.
