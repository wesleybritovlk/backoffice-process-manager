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
        path: '**',
        loadComponent: () =>
            import('./pages/not-found/not-found.page').then(m => m.NotFoundPage),
    }
];
