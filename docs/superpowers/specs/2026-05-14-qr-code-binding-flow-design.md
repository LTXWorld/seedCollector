# QR Code Binding Flow Design

## Goal

Implement the full QR label pool flow for seed sample collection: labels are pre-issued by the backend, scanned in the field, validated before local save, and finally bound to the saved sample during synchronization.

## Scope

This iteration stays inside the Android project. It adds the domain contract and an in-memory backend simulation so a real backend can replace the data implementation later without changing the collection screen.

## Architecture

The QR feature is modeled as a repository, not only as a scanner gateway. `QrScannerGateway` remains responsible for reading a code from the phone scanner. A new `QrCodeRepository` represents the backend QR label pool and exposes status lookup plus sample binding. The in-memory implementation seeds a small label pool, validates scanned codes, and marks labels as bound during sync.

## Data Flow

The app scans a QR label, queries the QR pool, and accepts only an unused label into the sample form. When the sample is saved locally, the code remains on the sample draft and a sync item is queued. During `syncAll()`, sample items are resolved back to their sample draft, the QR repository checks whether the label can still bind, and successful sync marks the label as bound to the sample, point, task, and timestamp.

## Error Handling

Unknown, already bound, or voided QR labels are rejected after scanning. If a label becomes unavailable before synchronization, the sample sync item fails with a clear business error and can be retried after the operator changes the sample label in a future edit flow.

## Testing

Unit tests cover QR status validation, successful sample binding during sync, and sync failure when a sample uses an already-bound QR label.
