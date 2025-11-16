import { Routes } from '@angular/router';

export const routes: Routes = [
    {
        path: '',
        loadComponent: () =>
            import('./layouts/public/public.layout').then(m => m.PublicLayout),
        loadChildren: () => Promise.resolve([
            {
                path: '',
                loadComponent: () =>
                    import('./pages/public-home/public-home.page').then(m => m.PublicHomePage)
            }
        ])
    },
    {
        path: 'oauth/:provider',
        loadComponent: () =>
            import('./pages/auth-callback/auth-callback.page').then(m => m.AuthCallbackPage)
    },
    {
        path: '**',
        loadComponent: () =>
            import('./pages/not-found/not-found.page').then(m => m.NotFoundPage),
    }
];
