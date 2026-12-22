# PocketPots Demo

An original Android wallet-and-savings-pots demo. All balances are simulated and stored locally on the device. No bank, UPI, payment, or real-money integration is included.

## Build an APK using only your phone

1. Download this ZIP and extract it.
2. In your phone browser, sign in to GitHub and create a new **public or private** repository named `PocketPots`.
3. Upload the *contents* of this folder (not the ZIP itself) to the repository, keeping the folder structure.
4. Open the repository's **Actions** tab. If prompted, enable GitHub Actions.
5. Select **Build PocketPots APK** and tap **Run workflow** (or wait for the first push build).
6. When the run completes, open it and download the `PocketPots-debug-apk` artifact.
7. Extract the downloaded artifact ZIP, tap `app-debug.apk`, and allow installation from your browser/files app if Android asks.

## App features in this starter build

- Wallet balance starts at ₹25,000.
- Sample Travel, Emergency and Shopping pots start with ₹5,000, ₹3,000 and ₹2,000.
- Create a pot.
- Add money from wallet to a pot.
- Withdraw money from a pot back to wallet.
- Recent transaction list.
- Data persists locally using SharedPreferences.

## Notes

- This is a demo/testing app, not a financial product.
- There is no authentication, server, bank connection, UPI, or actual transfer of money.
- Debug APK is suitable for personal testing. Do not distribute it as a production banking app.
