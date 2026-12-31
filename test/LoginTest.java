package lab;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;

class LoginTest {
    static final String OK="Study#26", BAD="Wrong#26";
    final LoginService svc=new LoginService(OK);
    LoginService.Reply call(String password,long now){
        return svc.login("admin",password,false,true,now);
    }
    void miss(int n){for(int i=0;i<n;i++) call(BAD,0);}

    // TC-04,05,06,08,09: FR-02
    @ParameterizedTest(name="{0}")
    @CsvSource({"TC-04,3,false,0,INVALID,0","TC-05,4,false,0,LOCKED,900",
                "TC-06,5,true,1,LOCKED,899","TC-08,5,true,899,LOCKED,1",
                "TC-09,5,true,900,OK,1800"})
    void lock(String tc,int n,boolean valid,long t,String code,long sec){
        miss(n);
        var r=call(valid?OK:BAD,t);
        assertEquals(code,r.code());
        assertEquals(sec,r.seconds());
        assertEquals(valid && t>=900,r.token()!=null);
    }
    @ParameterizedTest(name="{0}")
    @CsvSource({"TC-01,admin,8,OK","TC-02,admin,9,INVALID","TC-03,'',8,ACCOUNT",
      "TC-10,guest,8,INVALID","TC-11,'   ',8,ACCOUNT","TC-12,admin,0,PASSWORD",
      "TC-13,admin,7,PASSWORD","TC-14,admin,64,INVALID","TC-15,admin,65,PASSWORD",
      "TC-16,admin,8,OK","TC-17,admin,8,CAPTCHA","TC-18,admin,8,UNAVAILABLE",
      "TC-19,admin,8,OK","TC-20,admin,8,INVALID","TC-21,admin,8,ACCOUNT",
      "TC-22,admin,8,INVALID","TC-23,admin,8,INVALID","TC-24,admin,8,OK"})
    void inputs(String tc,String id,int length,String expected){
        if(tc.equals("TC-18")) svc.online=false;
        if(tc.equals("TC-19")) {
            miss(4);
            assertEquals("CAPTCHA",svc.login(id,BAD,false,false,0).code());
        }
        if(tc.equals("TC-20")) {miss(4);assertEquals("OK",call(OK,0).code());}
        if(tc.equals("TC-21")) id="a".repeat(33);
        if(tc.equals("TC-22")) id="a".repeat(32);
        if(tc.equals("TC-23")) id="a";
        String pass=length==8?OK:"x".repeat(length);
        if(tc.equals("TC-20")) pass=BAD;
        long start=System.nanoTime();
        var r=svc.login(id,pass,tc.equals("TC-16"),!tc.equals("TC-17"),1);
        long ms=(System.nanoTime()-start)/1000000;
        assertEquals(expected,r.code());
        if(expected.equals("OK")) {
            assertNotNull(r.token());
            assertEquals(tc.equals("TC-16")?604800:1800,r.seconds());
        } else assertNull(r.token());
        if(tc.equals("TC-24")) {
            System.out.println("TC-24 latency = "+ms+" ms");
            assertTrue(ms<2000);
        }
    }
    @ParameterizedTest(name="{0}")
    @CsvSource("TC-07")
    void storage(String tc){
        assertEquals(32,svc.digest().length);
        assertFalse(Arrays.equals(svc.digest(),new LoginService(OK).digest()));
    }
}
