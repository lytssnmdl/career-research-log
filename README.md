# Career Research Log

Career Research Log is an Android application for managing job-hunting preparation and research progress, designed for graduate students who need to handle research activities and career development in parallel.

## Overview

This app helps users organize company information, interview preparation items, interview reflection logs, and research progress logs in one place.

The project was developed as a personal Android app using Kotlin, Jetpack Compose, and Room Database.

## Background

As a PhD student conducting research while preparing for job interviews, I often needed to manage different types of information at the same time:

- Company research
- Selection status
- Interview preparation
- Interview reflections
- Research progress
- Paper submission and experiment preparation

These records were originally scattered across notes, documents, emails, and calendars.

Therefore, I designed and developed this app to centralize both job-hunting and research-related information.

## Features

### Company Management

Users can manage company information, including:

- Company name
- Position
- Selection status
- Priority
- Next event

Supported operations:

- Add company
- View company list
- View company details
- Edit company information
- Delete company

### Interview Preparation Checklist

Each company can have its own interview preparation items.

Users can:

- Add preparation items
- View preparation items by company
- Mark items as done or not done
- Delete preparation items

This feature is useful for managing items such as self-introduction, motivation for applying, research explanation, and reverse questions.

### Interview Log

Users can record interview reflections for each company.

Each interview log includes:

- Interview date
- Interviewer
- Questions asked
- Good points
- Improvements
- Learnings
- Next actions

Users can:

- Add interview logs
- View interview logs by company
- Delete interview logs

### Research Log

Users can record research-related progress.

Each research log includes:

- Date
- Category
- Title
- Content
- Progress percentage

This feature is intended for managing research tasks such as experiments, paper writing, ethics review, prototype development, and academic submissions.

Users can:

- Add research logs
- View research logs
- Delete research logs

## Tech Stack

- Kotlin
- Jetpack Compose
- Material 3
- Room Database
- Kotlin Coroutines
- Flow
- Android Studio

## Architecture

The app uses a simple layered structure:

UI Layer  
↓  
Repository Layer  
↓  
DAO Layer  
↓  
Room Database

Main data models:

- CompanyEntity
- PrepItemEntity
- InterviewLogEntity
- ResearchLogEntity

The app uses Room Database for local persistence.

Company-related preparation items and interview logs are associated with each company through companyId.

## Database Design

### CompanyEntity

Stores company and selection information.

Main fields:

- id
- name
- position
- status
- priority
- nextEvent

### PrepItemEntity

Stores interview preparation items linked to a company.

Main fields:

- id
- companyId
- title
- content
- isDone

### InterviewLogEntity

Stores interview reflection logs linked to a company.

Main fields:

- id
- companyId
- date
- interviewer
- questions
- goodPoints
- improvements
- learning
- nextActions

### ResearchLogEntity

Stores independent research progress logs.

Main fields:

- id
- date
- category
- title
- content
- progress

## Screenshots

### Dashboard

![Dashboard](./docs/screenshots/dashboard.png)

### Company List

![Company List](./docs/screenshots/company_list.png)

### Company Detail

![Company Detail](./docs/screenshots/company_detail.png)

### Research Logs

![Research Logs](./docs/screenshots/research_logs.png)

## What I Learned

Through this project, I practiced:

- Building Android UI with Jetpack Compose
- Managing local data with Room Database
- Designing data models based on a real personal workflow
- Implementing CRUD features
- Using Flow to observe database changes
- Structuring a small Android project with data and repository layers
- Designing a product based on my own research and job-hunting needs

## Future Work

Possible future improvements include:

- Calendar integration for interview schedules
- AI-based interview reflection summarization
- Markdown export for interview notes and research logs
- Search and filtering by company status or research category
- Better dashboard with upcoming events and progress summary
- UI refinement and screen-level code separation
- Formal database migration instead of destructive migration during development

## Project Purpose

This project was developed as a personal portfolio project to demonstrate Android development experience, product thinking, and the ability to design software based on real user needs.

The app reflects my own workflow as a PhD student who manages research activities, paper submissions, experiments, company research, and interview preparation in parallel.

## Japanese Summary

Career Research Log は、博士課程での研究活動と就職活動を一元管理するための Android アプリです。

Kotlin、Jetpack Compose、Room Database を用いて、企業情報、面接準備項目、面接後の振り返り、研究ログをローカル DB で管理できるように実装しました。

企業ごとの面接準備項目や面接ログを companyId によって紐づけ、就職活動の準備と振り返りを構造化して蓄積できる点を重視しました。

## Resume Description

Kotlin / Jetpack Compose / Room Database を用いて、博士課程での研究活動と就職活動を一元管理する Android アプリ「Career Research Log」を個人開発。企業情報、面接準備項目、面接後の振り返り、研究ログをローカル DB で管理し、登録・表示・更新・削除機能を実装した。Room による永続化、企業 ID に紐づく面接準備・面接ログの管理、Compose による画面実装を行った。