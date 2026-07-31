import { Routes } from '@angular/router';
import { InterviewLayoutComponent } from './layout/interview-layout.component';

/**
 * Interview Intelligence routes (lazy-loaded from app shell).
 * Child pages use loadComponent for finer code-splitting.
 */
export const INTERVIEW_INTELLIGENCE_ROUTES: Routes = [
  {
    path: '',
    component: InterviewLayoutComponent,
    children: [
      {
        path: 'interview',
        loadComponent: () =>
          import('./pages/interview-home.page').then((m) => m.InterviewHomePage),
        data: {
          title: 'Interview Intelligence',
          breadcrumb: 'Overview',
        },
      },
      {
        path: 'preparations',
        data: { breadcrumb: 'Preparations' },
        children: [
          {
            path: '',
            loadComponent: () =>
              import('./pages/preparations/preparations-list.page').then(
                (m) => m.PreparationsListPage
              ),
            data: { title: 'Preparations', breadcrumb: 'List' },
          },
          {
            path: 'new',
            loadComponent: () =>
              import('./pages/preparations/create-prep.page').then((m) => m.CreatePrepPage),
            data: { title: 'New preparation', breadcrumb: 'New', openCreate: true },
          },
          {
            path: ':id',
            loadComponent: () =>
              import('./pages/preparations/preparation-detail.page').then(
                (m) => m.PreparationDetailPage
              ),
            data: { title: 'Preparation detail', breadcrumb: 'Detail' },
          },
        ],
      },
      {
        path: 'practice',
        data: { breadcrumb: 'Practice' },
        children: [
          {
            path: '',
            loadComponent: () =>
              import('./pages/practice/practice-prep-picker.page').then(
                (m) => m.PracticePrepPickerPage
              ),
            data: { title: 'Question practice', breadcrumb: 'Workspaces' },
          },
          {
            path: ':prepId/:questionId',
            loadComponent: () =>
              import('./pages/practice/practice-workspace.page').then(
                (m) => m.PracticeWorkspacePage
              ),
            data: { title: 'Practice question', breadcrumb: 'Question' },
          },
          {
            path: ':prepId',
            loadComponent: () =>
              import('./pages/practice/practice-workspace.page').then(
                (m) => m.PracticeWorkspacePage
              ),
            data: { title: 'Practice workspace', breadcrumb: 'Workspace' },
          },
        ],
      },
      {
        path: 'mock',
        data: { breadcrumb: 'Mock interview' },
        children: [
          {
            path: '',
            loadComponent: () =>
              import('./pages/mock/mock-dashboard.page').then((m) => m.MockDashboardPage),
            data: { title: 'Mock interview', breadcrumb: 'Dashboard' },
          },
          {
            path: 'new',
            loadComponent: () =>
              import('./pages/mock/mock-create.page').then((m) => m.MockCreatePage),
            data: { title: 'New mock session', breadcrumb: 'New' },
          },
          {
            path: 'history',
            loadComponent: () =>
              import('./pages/mock/mock-history.page').then((m) => m.MockHistoryPage),
            data: { title: 'Mock history', breadcrumb: 'History' },
          },
          {
            path: 'session/:sessionId',
            loadComponent: () =>
              import('./pages/mock/mock-session.page').then((m) => m.MockSessionPage),
            data: { title: 'Mock session', breadcrumb: 'Session' },
          },
        ],
      },
      {
        path: 'learning',
        loadComponent: () =>
          import('./pages/learning/learning-dashboard.page').then((m) => m.LearningDashboardPage),
        data: {
          title: 'Learning dashboard',
          breadcrumb: 'Learning',
        },
      },
      {
        path: '',
        pathMatch: 'full',
        redirectTo: 'interview',
      },
    ],
  },
];
