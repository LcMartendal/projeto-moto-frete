import { Routes } from '@angular/router';
import { HomeComponent } from './pages/home/home.component';

export const routes: Routes = [
    { path: '', redirectTo: '/home', pathMatch: 'full' },

    { path: 'home', component: HomeComponent },

    {
        path: 'auth/login',
        loadComponent: () =>
            import('./pages/login/login.component').then((c) => c.LoginComponent),
    },

    {
        path: 'auth/cadastro',
        loadComponent: () =>
            import('./pages/cadastro/cadastro.component').then(
                (c) => c.CadastroComponent,
            ),
    },

    {
        path: 'perfil',
        loadComponent: () =>
            import('./pages/perfil-usuario/perfil-usuario.component').then(
                (c) => c.PerfilUsuarioComponent,
            ),
    },

    {
        path: 'motoboy',
        loadComponent: () =>
            import('./pages/motoboy/motoboy.component').then(
                (c) => c.MotoboyComponent,
            ),
        children: [
            {
                path: 'relatorios',
                loadComponent: () =>
                    import('./pages/motoboy/relatorios/relatorios.component').then(
                        (c) => c.RelatoriosComponent
                    )
            },
            {
                path: 'metas',
                loadComponent: () =>
                    import('./pages/motoboy/metas/metas.component').then((c) => c.MetasComponent)
            },
            {
                path: 'fretes-disponiveis',
                loadComponent: () =>
                    import('./pages/motoboy/frete-disponiveis/frete-disponiveis.component').then(
                        (c) => c.FreteComponent
                    )
            },
            {
                path: 'historico-corridas',
                loadComponent: () =>
                    import('./pages/motoboy/historico-corridas/historico-corridas.component').then(
                        (c) => c.HistoricoCorridasComponent
                    ),
            },
                        {
                path: 'corridas',
                loadComponent: () =>
                    import('./pages/motoboy/corridas/corridas.component').then(
                        (c) => c.CorridasComponent
                    ),
            },
            {
                path: '',
                redirectTo: 'relatorios',
                pathMatch: 'full',
            },
        ],
    },

    {
        path: 'solicitante-frete',
        loadComponent: () =>
            import('./pages/solicitante-frete/solicitante-frete.component').then(
                (c) => c.SolicitanteFreteComponent,
            ),
        children: [
            {
                path: 'novo',
                loadComponent: () =>
                    import('./pages/solicitante-frete/novo-frete/novo-frete.component').then(
                        (c) => c.NovoFreteComponent,
                    ),
            },
            {
                path: 'fretes-pendentes',
                loadComponent: () =>
                    import('./pages/solicitante-frete/fretes-pendentes/fretes-pendentes.component').then(
                        (c) => c.FretesPendentesComponent,
                    ),
            },
            {
                path: 'fretes-aceitos',
                loadComponent: () =>
                    import('./pages/solicitante-frete/fretes-aceitos/fretes-aceitos.component').then(
                        (c) => c.FretesAceitosComponent,
                    ),
            },
            {
                path: 'fretes-concluidos',
                loadComponent: () =>
                    import('./pages/solicitante-frete/fretes-concluidos/fretes-concluidos.component').then(
                        (c) => c.FretesConcluidosComponent,
                    ),
            },
            { path: '', redirectTo: 'novo', pathMatch: 'full' },
        ],
    },
];