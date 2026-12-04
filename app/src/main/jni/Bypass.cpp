#include <jni.h>
#include <string>
#include <list>
#include <vector>
#include <string.h>
#include <pthread.h>
#include <list>
#include <vector>
#include <string.h>
#include <pthread.h>
#include <thread>
#include <cstring>
#include <jni.h>
#include <unistd.h>
#include <fstream>
#include <unistd.h>
#include <sys/mman.h>
#include <cstdlib>
#include <iostream>
#include <unordered_map>
#include <string>
#include <cstdlib>
#include <ctime>
#include <dlfcn.h>
#include "Main/Tools.h" 
#include "Main/Logger.h"
#include "Main/oxorany.h"
#include "Main/obfuscate.h"
#include "Main/Utils.h"
#include "Main/KittyMemory/MemoryPatch.h"
#define targetLibName oxorany("libUE4.so")
#define targetLibName oxorany("libhdmpve.so")
#define targetLibName oxorany("libAntsVoice.so")
#define targetLibName oxorany("libanogs.so")
#include "Main/Macros.h"


#define __int8 char
#define __int16 short
#define __int32 int
#define __int64 long long

#define _BYTE  uint8_t
#define _WORD  uint16_t
#define _DWORD uint32_t
#define _QWORD uint64_t
#define _QWORD __int64
#define _DWORD long
#define atomic_load
#define _BOOL8 uint64_t
#define _strncpy_chk
#define is_mul_ok
#define HIDWORD
#define j_AnoSDKInit
#define BYTE2
#define HIBYTE
#define AnoSDKGetReportData2_0
#define _DWORD uint32_t
#define _QWORD long
#define _DWORD long
#define _BYTE long
#define _WORD long
#define _OWORD long
#define LOWORD
#define LODWORD
#define _ReadStatusReg
#define off_663DA0
#define  ARM64_SYSREG
#define __strcpy_chk

DWORD libanogsBase = 0;
DWORD libUE4Base = 0;
DWORD libanogsAlloc = 0;
DWORD libUE4Alloc = 0;
DWORD NewBase = 0;
size_t libanogsSize = 0x3FD4E9;
char *Offset;




// ADD HOOK







__int64 (*osub_40ACF0)(__int64 a1, __int64 a2) = 0;
__int64 hsub_40ACF0(__int64 a1, __int64 a2) {
    __android_log_print(ANDROID_LOG_INFO, "Hook", "Hooked! a1: %llx, a2: %llx", a1, a2);
    __int64 result = osub_40ACF0(a1, a2);
    return result;
}//Xlox


size_t SHIPER_SKIN(char *s) {
 static const std::unordered_map<std::string, std::string> replacements = {
 {"403006", "1406791"},
 {"1405385", "1407522"},
 {"1405269","1407107"},
 {"404151", "1404050"},
 {"1405884", "1406327"},
 {"1405113", "1407387"},
 {"1405548", "1407366"},
 {"1521560", "1402578"},
 {"1521575", "1403238"},
 {"1404008", "1406469"},
 {"1405092", "1407103"},
 {"1407079", "1407219"},
 {"403003", "1407286"},
 {"403020", "1405628"},
 {"403032", "1407470"},
 {"403224", "1406891"},
 {"403160", "1406386"},
 {"403002", "1407387"},
 {"403198", "1400687"},
 {"403124", "1406387"},
 {"1404008", "1405623"},
 {"403193", "1407103"},
 {"403192", "1407219"},
 {"403153", "1407453"},
 {"1400043", "1405163"},
 {"403162", "1407277"},
 {"404056", "1404191"},
 {"403177", "1407079"},
 {"1400100", "1400782"},
 {"403195", "1400569"},
 {"403163", "1404049"},
 {"404001", "1404050"},
 {"404049", "1404002"},
 {"404026", "1400650"},
 {"405053", "1404051"},
 {"405022", "1404003"},
 {"402046", "474031"},
 {"10100100", "1101001242"},
 {"10100300", "1101003070"},
 {"10100400", "1101004046"},
 {"10100600", "1101006062"},
 {"10501000", "1105010019"},
 {"10300700", "1103007028"},
 {"10100500", "1101005038"},
 {"10100800", "1101008081"},
 {"10110200", "1101102017"},
 {"10110000", "1101100012"},
 {"10200100", "1102001120"},
 {"10210500", "1102105012"},
 {"10200200", "1102002136"},
 {"10200300", "1102003080"},
 {"10300100", "1103001191"},
 {"10301200", "1103012019"},
 {"10300300", "1103003087"},
 {"10300200", "1103002087"},
 {"20301500", "1030070213"},
 {"20300500", "1030070212"},
 {"2001001", "2002941"},
 {"2200101", "12212201"},
 {"2200301", "12209901"},
 {"2005037", "2005064"},
 {"2005038", "2005058"},
 {"2005047", "2005078"},
 {"1501001051", "1501001174"},
 {"1501002051", "1501002174"},
 {"1501003051", "1501003174"},
 {"101001300", "1101001213"},
 {"101001400", "1101001213"},
 {"101001500", "1101001213"},
 {"101001600", "1101001213"},
 {"101001700", "1101001213"},
 {"102105300", "1102105012"},
 {"102105400", "1102105012"},
 {"102105500", "1102105012"},
 {"102105600", "1102105012"},
 {"102105700", "1102105012"},
 {"103007300", "1103007028"},
 {"103007400", "1103007028"},
 {"103007500", "1103007028"},
 {"103007600", "1103007028"},
 {"103007700", "1103007028"}
 };

 auto it = replacements.find(s);
 if (it != replacements.end()) {
 strcpy(s, it->second.c_str());
 return strlen(s);
 }
 return strlen(s);
}




			 
			 
void * Bypass_thread(void *) {
    LOGI(OBFUSCATE("libanogs.so"));

    do {
        sleep(1);
    } while (!isLibraryLoaded(targetLibName));
    #if defined(__aarch64__)

HOOK_LIB_NO_ORIG("libUE4.so","0xD18F3F0", SHIPER_SKIN);
		
HOOK_LIB("libanogs.so", "0x40ACF0", hsub_40ACF0, osub_40ACF0); //1day Offline Flag

//PATCH_LIB("libanogs.so", "0x22F374", "C0 03 5F D6");

//MemoryPatch::createWithHex("libanogs.so",0x22F374,"C0 03 5F D6").Modify(); // 37

//PATCH_LIB("libanogs.so", "0x2707EC", "00 00 80 D2 C0 03 5F D6");

PATCH_LIB("libanogs.so", "0x4DE660", "C0 03 5F D6");//RET-0
//PATCH_LIB("libanogs.so", "0x3379F0", "C0 03 5F D6");//RET-0
PATCH_LIB("libanogs.so", "0x4DE660", "C0 03 5F D6");//RET-0

PATCH_LIB("libanogs.so", "0x2F43B0", "C0 03 5F D6");
PATCH_LIB("libanogs.so", "0x2F43B0", "00 00 80 D2 C0 03 5F D6");

PATCH_LIB("libanogs.so", "0x21813C", "C0 03 5F D6");//InGame
PATCH_LIB("libanogs.so", "0x2191B0", "C0 03 5F D6");
PATCH_LIB("libanogs.so", "0x218EE8", "C0 03 5F D6");//LOBBY

PATCH_LIB("libanogs.so", "0x318894", "00 00 80 D2 C0 03 5F D6");

PATCH_LIB("libanogs.so", "0x328BB8", "00 00 80 D2 C0 03 5F D6");
PATCH_LIB("libanogs.so", "0x3AE4DC", "00 00 80 D2 C0 03 5F D6");

MemoryPatch::createWithHex("libUE4.so",0x7E67494,"00 00 80 D2 C0 03 5F D6").Modify(); // so


    #endif
    return NULL;
}


__attribute__((constructor))
void lib_main() {
    pthread_t ptid;
    pthread_create(&ptid, NULL, Bypass_thread, NULL);
}



