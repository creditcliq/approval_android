# Changelog

All notable changes to the CreditChek Approval Android SDK.

## 1.0.8

### Added
- **Income module**: the customer agrees to share a bank statement, fills in their personal details and uploads a PDF statement. The bank is picked from a searchable bottom sheet, and the account name is looked up automatically when the 10th account-number digit is entered.
- **Credit module**: the customer agrees to share their credit history, confirms their personal details (prefilled from `userData` or an earlier Identity step), then picks a country, credit bureau and report type. The SDK pulls the report and shows the result.
- **Recova module**: the customer reviews a direct debit mandate, adds the bank account to debit, and authorizes it with a micro-deposit transfer.
- Income, Credit and Recova report `pending`, `completed` or `failed` to the widget session.
- Modules run in the order set in the widget configuration on the dashboard.

## 1.0.7

### Changed
- Simplified how module results are handled in the flow coordinator.
- The brand logo has rounded corners.
- Expanded the consumer ProGuard / R8 rules to keep ML Kit and TensorFlow Lite classes in release builds.

## 1.0.6

### Changed
- Production base URL is now `https://api.creditchek.africa/v1/`.

## 1.0.5

### Added
- Configuration is loaded from the dashboard using `widgetId` (theme colour, logo, module order and environment).

### Fixed
- JitPack build: removed the foojay resolver plugin.

## 1.0.4

### Changed
- Reorganised the project into feature flow navigators and shared core components.
- Added your business theme and logo to the verification screens.

## 1.0.3 and earlier

- NIN verification and the document selection screen, alongside BVN.
- Active face liveness check matched against the BVN or NIN photo.
