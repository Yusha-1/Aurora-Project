package otopark.model;
import otopark.kutuphane.Sure;

public class Tarife {
   private final double saatlikUcret;
   private final int ucretsizDakika;
   
   //TEMEL YAPILANDIRICI
   public Tarife(double saatlikUcret , int ucretsizDakika) { 

    if(saatlikUcret<0) 
       throw new IllegalArgumentException("Saatlik ücret negatif olamaz.");

    if(ucretsizDakika<0)
       throw new IllegalArgumentException("Ücretsiz dakika negatif olamaz.");

	   this.saatlikUcret = saatlikUcret;
	   this.ucretsizDakika = ucretsizDakika;
   }
   //KOPYA İŞLEMİ İÇİN ÇAĞIRILACAK YAPILANDIRICI
  public Tarife(Tarife diger){
   //KOPYA İŞLEMİ YANİ new Tarife(kopya) GirisKaydı yapılandırıcısında yapılacak   
   if(diger ==null){
      throw new IllegalArgumentException("Kopyalanacak tarife boş olamaz");

   } 
   this.saatlikUcret=diger.saatlikUcret;
   this.ucretsizDakika=diger.ucretsizDakika;

  }
   //SÜRE FARKINDAN ÜCRET HESAPLAMA FONKSİYONU 
  public double ucretHesapla(Sure sure ){
   if (sure == null) {
            throw new IllegalArgumentException("Süre boş olamaz.");
        }

   long toplamDakika = sure.toplamDakika();
  
    if (toplamDakika <0) 
      toplamDakika =0;

    if(toplamDakika <=ucretsizDakika)
      return 0.0;

   long ucretliDakika = toplamDakika - ucretsizDakika;
   //Burada süreyi biraz bile aşarsa yeni saate girdiği için saatei yukarıya yuvarlıyoruz 
   long ucretliSaat = (ucretliDakika + 59) / 60;
      return ucretliSaat * saatlikUcret; 
  }
   public double getSaatlikUcret() { return saatlikUcret ;} 
   public int getUcretsizDakika()  { return ucretsizDakika ;}

   @Override 
   public String toString(){
     
     return "Tarife {saatlikUcret=" + saatlikUcret + ", ucretsizDakika=" + ucretsizDakika + "}";
   }

}

