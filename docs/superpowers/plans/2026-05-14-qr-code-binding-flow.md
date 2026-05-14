# QR Code Binding Flow Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the full QR label pool and sample binding flow inside the existing Android project.

**Architecture:** Keep phone scanning separate from QR label lifecycle. Add QR label models and a `QrCodeRepository` contract, implement an in-memory QR backend, then wire collection and sync flows through it.

**Tech Stack:** Kotlin, Android Gradle modules, kotlinx.coroutines, JUnit 4.

---

### Task 1: QR Domain Contract

**Files:**
- Create: `core/model/src/main/java/com/seed/core/model/QrCode.kt`
- Modify: `core/contract/src/main/java/com/seed/core/contract/Gateways.kt`

- [ ] Write failing tests that reference QR status and binding APIs.
- [ ] Run `gradle :core:data:testDebugUnitTest` and confirm compilation fails because QR types are missing.
- [ ] Add QR label model and repository contract.
- [ ] Re-run the focused test command.

### Task 2: In-Memory QR Backend

**Files:**
- Create: `core/data/src/main/java/com/seed/core/data/InMemoryQrCodeRepository.kt`
- Modify: `core/data/src/main/java/com/seed/core/data/AppContainer.kt`
- Test: `core/data/src/test/java/com/seed/core/data/QrCodeBindingFlowTest.kt`

- [ ] Implement label lookup, bind success, duplicate binding failure, and seeded labels.
- [ ] Verify focused tests.

### Task 3: Sync Integration

**Files:**
- Modify: `core/contract/src/main/java/com/seed/core/contract/CollectionRepository.kt`
- Modify: `core/data/src/main/java/com/seed/core/data/InMemoryCollectionRepository.kt`
- Modify: `core/data/src/main/java/com/seed/core/data/InMemorySyncRepository.kt`
- Modify: `app/src/main/java/com/seed/app/feature/collection/CollectionViewModel.kt`

- [ ] Expose sample lookup for sync.
- [ ] Make sample sync bind QR labels through `QrCodeRepository`.
- [ ] Validate scanned code status in the collection ViewModel before filling `bagCode`.
- [ ] Verify focused tests and app compilation.

### Task 4: UI And Documentation Polish

**Files:**
- Modify: `app/src/main/java/com/seed/app/feature/collection/CollectionScreen.kt`
- Modify: `README.md`
- Modify: `docs/SeedCollector_项目架构说明_2026-04-09.md`

- [ ] Rename the scan button and user-facing messages to reflect QR label validation.
- [ ] Document the QR pool flow and replacement point for a real backend.
- [ ] Run final verification.
