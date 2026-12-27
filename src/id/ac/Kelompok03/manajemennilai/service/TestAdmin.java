package id.ac.kelompok03.manajemennilai.service;
public class TestAdmin {
 public static void main(String[] args)throws Exception{
  long[] counts=AdminService.counts("ADMIN");System.out.println("Dashboard: "+java.util.Arrays.toString(counts));
  for(String menu:AdminService.menu())if(!menu.equals("Dashboard"))System.out.println(menu+": "+AdminService.baca(menu,"ADMIN").size()+" baris");
  try{AdminService.counts("MAHASISWA");throw new AssertionError("Hak akses gagal");}catch(SecurityException expected){System.out.println("Penolakan non-admin: OK");}
  System.out.println("Tes baca dan hak akses selesai.");
 }
}
