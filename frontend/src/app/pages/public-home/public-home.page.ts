import { Component } from '@angular/core';
import { IconComponent } from "../../components/icon/icon.component";
import { ModalService } from '../../services/modal.service';
import { MatCard } from "@angular/material/card";

@Component({
  selector: 'app-public-home',
  imports: [IconComponent, MatCard],
  templateUrl: './public-home.page.html',
  styleUrl: './public-home.page.scss'
})
export class PublicHomePage {
  constructor(private readonly modal: ModalService) {
  }

  openAuthModal() {
    this.modal.open('auth');
  }

  features = [
    { icon: 'document-text', title: 'Criar Processos', description: 'Inicie novos processos e chamados de forma rápida e organizada com formulários intuitivos.' },
    { icon: 'message-text', title: 'Comentários e Histórico', description: 'Acompanhe toda a comunicação com histórico completo de interações e atualizações.' },
    { icon: 'trend-up', title: 'Atualizar Status', description: 'Gerencie o andamento de cada processo com status claros e atualizações em tempo real.' },
    { icon: 'people', title: 'Colaboração em Equipe', description: 'Permita que toda a equipe acompanhe e contribua com os processos em andamento.' }
  ];

  workflow = [
    { icon: 'document-text', title: 'Criação', description: 'Funcionário cria um novo processo' },
    { icon: 'people', title: 'Acompanhamento', description: 'Equipe visualiza e acompanha' },
    { icon: 'message-text', title: 'Interação', description: 'Comentários e atualizações' },
    { icon: 'tick-circle', title: 'Conclusão', description: 'Processo finalizado com sucesso' }
  ];

  stats = [
    { icon: 'clock', label: 'Processos Ativos', value: '124', color: 'info' },
    { icon: 'tick-circle', label: 'Concluídos Hoje', value: '38', color: 'success' },
    { icon: 'people', label: 'Equipe Online', value: '15', color: 'primary' }
  ];
}
