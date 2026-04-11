import { Routes } from '@angular/router';
import {Dashboard} from './component/dashboard/dashboard';
import {DepartmentComponent} from './component/department/list-department/department';
import {HospitalizationList} from './component/hospitalization/list-hospitalization/list-hospitalization';
import {PatientHistoryComponent} from './component/hospitalization/patient-history/patient-history';
import {HospitalizationReportComponent} from './component/hospitalization/hospitalization-report/hospitalization-report';
import {ClinicalMonitoringComponent} from './component/clinical-monitoring/clinical-monitoring';
import {DoctorAlertsBellComponent} from './component/doctor-alerts-bell/doctor-alerts-bell';
import {BedManagementComponent} from './component/bed-management/bed-management';

export const routes: Routes = [
  {path:"dashboard",component:Dashboard,title:"KidneyLand - Dashboard"},
  {path:"department",component:DepartmentComponent,title:"KidneyLand - Department"},
  {path: 'Bed', component: BedManagementComponent },


  {path: 'hospitalization', component: HospitalizationList },
  { path: 'hospitalization/history', component: PatientHistoryComponent },
  { path: 'hospitalization/report/:id', component: HospitalizationReportComponent },
  { path: 'monitoring/:id', component: ClinicalMonitoringComponent },
  {path: 'Doctor', component: DoctorAlertsBellComponent }


];




