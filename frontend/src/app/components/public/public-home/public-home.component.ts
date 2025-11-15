import { Component } from '@angular/core';

@Component({
  selector: 'app-public-home',
  imports: [],
  templateUrl: './public-home.component.html',
  styleUrl: './public-home.component.scss'
})
export class PublicHomeComponent {
  features = [
    { title: 'Criar Processos', description: 'Inicie novos processos e chamados de forma rápida e organizada com formulários intuitivos.' },
    { title: 'Comentários e Histórico', description: 'Acompanhe toda a comunicação com histórico completo de interações e atualizações.' },
    { title: 'Atualizar Status', description: 'Gerencie o andamento de cada processo com status claros e atualizações em tempo real.' },
    { title: 'Colaboração em Equipe', description: 'Permita que toda a equipe acompanhe e contribua com os processos em andamento.' }
  ];

  workflow = [
    { title: 'Criação', description: 'Funcionário cria um novo processo' },
    { title: 'Acompanhamento', description: 'Equipe visualiza e acompanha' },
    { title: 'Interação', description: 'Comentários e atualizações' },
    { title: 'Conclusão', description: 'Processo finalizado com sucesso' }
  ];

  stats = [
    { label: 'Processos Ativos', value: '124', color: 'info' },
    { label: 'Concluídos Hoje', value: '38', color: 'success' },
    { label: 'Equipe Online', value: '15', color: 'primary' }
  ];
}
